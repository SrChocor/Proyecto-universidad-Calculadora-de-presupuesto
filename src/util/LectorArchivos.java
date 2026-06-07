package util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Lee extractos bancarios .xlsx y .csv sin dependencias externas.
 * Un .xlsx es un ZIP de XML: se parsea xl/sharedStrings.xml y xl/worksheets/sheet1.xml.
 */
public class LectorArchivos {

    public static List<String[]> leer(File archivo) throws Exception {
        String nombre = archivo.getName().toLowerCase();
        if (nombre.endsWith(".xlsx")) {
            return leerXlsx(archivo);
        } else if (nombre.endsWith(".csv") || nombre.endsWith(".txt")) {
            return leerCsv(archivo);
        } else if (nombre.endsWith(".xls")) {
            throw new Exception("El formato .xls (Excel antiguo) no es soportado.\n"
                + "Abre el archivo en Excel y guárdalo como .xlsx o .csv.");
        }
        throw new Exception("Formato no soportado: " + nombre
            + "\nUsa archivos .xlsx o .csv.");
    }

    private static List<String[]> leerCsv(File archivo) throws Exception {
        List<String[]> filas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            char delim = 0;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) continue;
                if (delim == 0) delim = detectarDelimitador(linea);
                filas.add(parsearLineaCsv(linea, delim));
            }
        }
        return filas;
    }

    private static char detectarDelimitador(String linea) {
        int comas = contar(linea, ',');
        int puntoComas = contar(linea, ';');
        int tabs = contar(linea, '\t');
        if (puntoComas >= comas && puntoComas >= tabs) return ';';
        if (tabs >= comas) return '\t';
        return ',';
    }

    private static int contar(String s, char c) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) n++;
        return n;
    }

    /** Parsea una línea CSV respetando comillas dobles. */
    private static String[] parsearLineaCsv(String linea, char delim) {
        List<String> celdas = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean enComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                if (enComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++;
                } else {
                    enComillas = !enComillas;
                }
            } else if (c == delim && !enComillas) {
                celdas.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        celdas.add(sb.toString().trim());
        return celdas.toArray(new String[0]);
    }

    private static List<String[]> leerXlsx(File archivo) throws Exception {
        try (ZipFile zip = new ZipFile(archivo)) {
            List<String> sharedStrings = leerSharedStrings(zip);
            ZipEntry sheet = encontrarPrimeraHoja(zip);
            if (sheet == null) {
                throw new Exception("No se encontró ninguna hoja de cálculo en el archivo.");
            }
            return leerHoja(zip, sheet, sharedStrings);
        }
    }

    private static List<String> leerSharedStrings(ZipFile zip) throws Exception {
        List<String> strings = new ArrayList<>();
        ZipEntry entry = zip.getEntry("xl/sharedStrings.xml");
        if (entry == null) return strings;

        try (InputStream is = zip.getInputStream(entry)) {
            Document doc = nuevoBuilder().parse(is);
            NodeList siList = doc.getElementsByTagName("si");
            for (int i = 0; i < siList.getLength(); i++) {
                Element si = (Element) siList.item(i);
                // Una <si> puede tener varios <t> (texto enriquecido); concatenarlos
                StringBuilder sb = new StringBuilder();
                NodeList tList = si.getElementsByTagName("t");
                for (int j = 0; j < tList.getLength(); j++) {
                    sb.append(tList.item(j).getTextContent());
                }
                strings.add(sb.toString());
            }
        }
        return strings;
    }

    private static ZipEntry encontrarPrimeraHoja(ZipFile zip) {
        ZipEntry directa = zip.getEntry("xl/worksheets/sheet1.xml");
        if (directa != null) return directa;
        var entries = zip.entries();
        while (entries.hasMoreElements()) {
            ZipEntry e = entries.nextElement();
            if (e.getName().startsWith("xl/worksheets/sheet") && e.getName().endsWith(".xml")) {
                return e;
            }
        }
        return null;
    }

    private static List<String[]> leerHoja(ZipFile zip, ZipEntry sheet,
                                           List<String> sharedStrings) throws Exception {
        List<String[]> filas = new ArrayList<>();
        try (InputStream is = zip.getInputStream(sheet)) {
            Document doc = nuevoBuilder().parse(is);
            NodeList rows = doc.getElementsByTagName("row");

            for (int i = 0; i < rows.getLength(); i++) {
                Element row = (Element) rows.item(i);
                NodeList celdas = row.getElementsByTagName("c");

                List<String> valores = new ArrayList<>();
                for (int j = 0; j < celdas.getLength(); j++) {
                    Element c = (Element) celdas.item(j);
                    int colIdx = columnaDesdeRef(c.getAttribute("r"));

                    // Rellenar celdas vacías intermedias
                    while (valores.size() < colIdx) valores.add("");

                    valores.add(valorCelda(c, sharedStrings));
                }
                filas.add(valores.toArray(new String[0]));
            }
        }
        return filas;
    }

    private static String valorCelda(Element c, List<String> sharedStrings) {
        String tipo = c.getAttribute("t");

        if ("inlineStr".equals(tipo)) {
            NodeList tList = c.getElementsByTagName("t");
            StringBuilder sb = new StringBuilder();
            for (int k = 0; k < tList.getLength(); k++) sb.append(tList.item(k).getTextContent());
            return sb.toString();
        }

        NodeList vList = c.getElementsByTagName("v");
        if (vList.getLength() == 0) return "";
        String raw = vList.item(0).getTextContent();

        if ("s".equals(tipo)) {
            try {
                int idx = Integer.parseInt(raw.trim());
                if (idx >= 0 && idx < sharedStrings.size()) return sharedStrings.get(idx);
            } catch (NumberFormatException ignored) {}
            return raw;
        }
        return raw;
    }

    /** Convierte la referencia de celda (ej "C5") al índice de columna (0-based). */
    private static int columnaDesdeRef(String ref) {
        if (ref == null || ref.isEmpty()) return 0;
        int col = 0;
        for (int i = 0; i < ref.length(); i++) {
            char ch = ref.charAt(i);
            if (Character.isLetter(ch)) {
                col = col * 26 + (Character.toUpperCase(ch) - 'A' + 1);
            } else {
                break;
            }
        }
        return col - 1;
    }

    private static DocumentBuilder nuevoBuilder() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        return factory.newDocumentBuilder();
    }
}
