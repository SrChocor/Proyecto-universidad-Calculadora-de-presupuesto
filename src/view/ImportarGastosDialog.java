package view;

import controller.HomeController;
import model.Categoria;
import util.LectorArchivos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class ImportarGastosDialog extends JDialog {

    private final HomeController homeController;
    private final int usuarioId;
    private final List<Categoria> categorias;

    private List<String[]> filas;
    private int numColumnas = 0;
    private boolean importado = false;
    private int totalImportados = 0;

    private final JTextField txtRuta = new JTextField();
    private final JTable tablaPreview = new JTable();
    private final JCheckBox chkEncabezado = new JCheckBox("La primera fila contiene encabezados", true);

    private final JComboBox<String> cmbFecha = new JComboBox<>();
    private final JComboBox<String> cmbValor = new JComboBox<>();
    private final JComboBox<String> cmbLugar = new JComboBox<>();
    private final JComboBox<String> cmbDescripcion = new JComboBox<>();
    private final JComboBox<String> cmbCategoriaCol = new JComboBox<>();
    private final JComboBox<Categoria> cmbCategoriaDefault = new JComboBox<>();

    private final JButton btnImportar = new JButton("Importar gastos");

    public ImportarGastosDialog(Frame parent, HomeController homeController,
                                int usuarioId, List<Categoria> categorias) {
        super(parent, "Importar extracto bancario", true);
        this.homeController = homeController;
        this.usuarioId = usuarioId;
        this.categorias = categorias;

        construirUI();
        setSize(820, 560);
        setLocationRelativeTo(parent);
    }

    public boolean fueImportado() { return importado; }
    public int getTotalImportados() { return totalImportados; }

    private void construirUI() {
        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        JButton btnExaminar = new JButton("Seleccionar archivo...");
        txtRuta.setEditable(false);
        JLabel info = new JLabel("Formatos: .xlsx o .csv (extractos de banco)");
        info.setFont(info.getFont().deriveFont(Font.ITALIC, 11f));

        top.add(new JLabel("Archivo:"), BorderLayout.WEST);
        top.add(txtRuta, BorderLayout.CENTER);
        top.add(btnExaminar, BorderLayout.EAST);

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.add(top, BorderLayout.CENTER);
        topWrap.add(info, BorderLayout.SOUTH);
        add(topWrap, BorderLayout.NORTH);

        tablaPreview.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane scroll = new JScrollPane(tablaPreview);
        scroll.setBorder(BorderFactory.createTitledBorder("Vista previa"));
        add(scroll, BorderLayout.CENTER);

        JPanel sur = new JPanel(new BorderLayout(8, 8));

        JPanel mapeo = new JPanel(new GridLayout(3, 4, 8, 6));
        mapeo.setBorder(BorderFactory.createTitledBorder("Asignar columnas a los campos del gasto"));
        mapeo.add(new JLabel("Fecha *:"));         mapeo.add(cmbFecha);
        mapeo.add(new JLabel("Valor *:"));         mapeo.add(cmbValor);
        mapeo.add(new JLabel("Lugar:"));           mapeo.add(cmbLugar);
        mapeo.add(new JLabel("Descripción:"));     mapeo.add(cmbDescripcion);
        mapeo.add(new JLabel("Columna categoría:")); mapeo.add(cmbCategoriaCol);
        mapeo.add(new JLabel("Categoría por defecto:")); mapeo.add(cmbCategoriaDefault);

        for (Categoria c : categorias) cmbCategoriaDefault.addItem(c);

        JPanel acciones = new JPanel(new BorderLayout());
        acciones.add(chkEncabezado, BorderLayout.WEST);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancelar = new JButton("Cancelar");
        btnImportar.setEnabled(false);
        botones.add(btnCancelar);
        botones.add(btnImportar);
        acciones.add(botones, BorderLayout.EAST);

        sur.add(mapeo, BorderLayout.CENTER);
        sur.add(acciones, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);

        btnExaminar.addActionListener(e -> seleccionarArchivo());
        btnCancelar.addActionListener(e -> dispose());
        btnImportar.addActionListener(e -> importar());
        chkEncabezado.addActionListener(e -> { refrescarPreview(); autodetectarColumnas(); });
    }

    private void seleccionarArchivo() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Selecciona el extracto bancario");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Excel / CSV (*.xlsx, *.csv)", "xlsx", "csv", "txt"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File archivo = fc.getSelectedFile();
        txtRuta.setText(archivo.getAbsolutePath());

        try {
            filas = LectorArchivos.leer(archivo);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "No se pudo leer el archivo:\n" + ex.getMessage(),
                "Error de lectura", JOptionPane.ERROR_MESSAGE);
            filas = null;
            btnImportar.setEnabled(false);
            return;
        }

        if (filas == null || filas.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "El archivo está vacío.", "Aviso", JOptionPane.WARNING_MESSAGE);
            btnImportar.setEnabled(false);
            return;
        }

        numColumnas = filas.stream().mapToInt(f -> f.length).max().orElse(0);
        llenarCombosColumnas();
        refrescarPreview();
        autodetectarColumnas();
        btnImportar.setEnabled(true);
    }

    private void llenarCombosColumnas() {
        JComboBox<String>[] combos = new JComboBox[]{
            cmbFecha, cmbValor, cmbLugar, cmbDescripcion, cmbCategoriaCol
        };
        for (JComboBox<String> cmb : combos) cmb.removeAllItems();

        // Las columnas opcionales pueden quedar sin asignar
        cmbLugar.addItem("(ninguna)");
        cmbDescripcion.addItem("(ninguna)");
        cmbCategoriaCol.addItem("(ninguna)");

        String[] encabezados = obtenerEncabezados();
        for (int i = 0; i < numColumnas; i++) {
            String etiqueta = "Col " + (i + 1) + (encabezados[i].isEmpty() ? "" : " - " + encabezados[i]);
            for (JComboBox<String> cmb : combos) cmb.addItem(etiqueta);
        }
    }

    private String[] obtenerEncabezados() {
        String[] enc = new String[numColumnas];
        for (int i = 0; i < numColumnas; i++) enc[i] = "";
        if (chkEncabezado.isSelected() && !filas.isEmpty()) {
            String[] primera = filas.get(0);
            for (int i = 0; i < numColumnas && i < primera.length; i++) {
                enc[i] = primera[i] == null ? "" : primera[i].trim();
            }
        }
        return enc;
    }

    private void refrescarPreview() {
        if (filas == null) return;
        String[] encabezados = obtenerEncabezados();
        String[] cols = new String[numColumnas];
        for (int i = 0; i < numColumnas; i++) {
            cols[i] = encabezados[i].isEmpty() ? "Col " + (i + 1) : encabezados[i];
        }

        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        int inicio = chkEncabezado.isSelected() ? 1 : 0;
        int mostradas = 0;
        for (int i = inicio; i < filas.size() && mostradas < 50; i++, mostradas++) {
            String[] fila = filas.get(i);
            Object[] vals = new Object[numColumnas];
            for (int j = 0; j < numColumnas; j++) vals[j] = j < fila.length ? fila[j] : "";
            modelo.addRow(vals);
        }
        tablaPreview.setModel(modelo);
        for (int i = 0; i < tablaPreview.getColumnCount(); i++) {
            tablaPreview.getColumnModel().getColumn(i).setPreferredWidth(120);
        }
    }

    /** Intenta adivinar qué columna corresponde a cada campo por su encabezado. */
    private void autodetectarColumnas() {
        if (filas == null) return;
        String[] enc = obtenerEncabezados();
        for (int i = 0; i < numColumnas; i++) {
            String h = enc[i].toLowerCase();
            if (contiene(h, "fecha", "date")) cmbFecha.setSelectedIndex(i);
            if (contiene(h, "valor", "monto", "importe", "amount", "débito", "debito", "cargo"))
                cmbValor.setSelectedIndex(i);
            if (contiene(h, "lugar", "comercio", "establecimiento", "beneficiario"))
                cmbLugar.setSelectedIndex(i + 1);   // +1 por la opción "(ninguna)"
            if (contiene(h, "descrip", "concepto", "detalle", "referencia"))
                cmbDescripcion.setSelectedIndex(i + 1);
            if (contiene(h, "categor", "tipo"))
                cmbCategoriaCol.setSelectedIndex(i + 1);
        }
    }

    private boolean contiene(String texto, String... claves) {
        for (String k : claves) if (texto.contains(k)) return true;
        return false;
    }

    private void importar() {
        if (filas == null || filas.isEmpty()) return;

        int colFecha = cmbFecha.getSelectedIndex();
        int colValor = cmbValor.getSelectedIndex();
        int colLugar = cmbLugar.getSelectedIndex() - 1;          // -1 por "(ninguna)"
        int colDesc = cmbDescripcion.getSelectedIndex() - 1;
        int colCat = cmbCategoriaCol.getSelectedIndex() - 1;
        Categoria catDefault = (Categoria) cmbCategoriaDefault.getSelectedItem();

        if (colFecha < 0 || colValor < 0) {
            JOptionPane.showMessageDialog(this,
                "Debes asignar al menos las columnas de Fecha y Valor.",
                "Faltan columnas", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (catDefault == null) {
            JOptionPane.showMessageDialog(this,
                "No hay categorías disponibles. Crea una primero.",
                "Sin categorías", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int inicio = chkEncabezado.isSelected() ? 1 : 0;
        int ok = 0, omitidas = 0;

        for (int i = inicio; i < filas.size(); i++) {
            String[] fila = filas.get(i);

            String fechaRaw = celda(fila, colFecha);
            String valorRaw = celda(fila, colValor);
            if (fechaRaw.isBlank() && valorRaw.isBlank()) continue;

            double valor = parsearValor(valorRaw);
            String fecha = parsearFecha(fechaRaw);

            if (valor <= 0 || fecha == null) { omitidas++; continue; }

            String lugar = colLugar >= 0 ? celda(fila, colLugar) : "";
            String desc = colDesc >= 0 ? celda(fila, colDesc) : "";

            // Resolver categoría: por columna si coincide, si no la por defecto
            int categoriaId = catDefault.getId();
            if (colCat >= 0) {
                String catNombre = celda(fila, colCat);
                Categoria match = buscarCategoria(catNombre);
                if (match != null) categoriaId = match.getId();
            }

            boolean guardado = homeController.guardarGasto(
                valor, fecha, lugar, desc, categoriaId, usuarioId);
            if (guardado) ok++; else omitidas++;
        }

        totalImportados = ok;
        importado = ok > 0;

        JOptionPane.showMessageDialog(this,
            "Importación finalizada.\n\n"
            + "Gastos importados: " + ok + "\n"
            + "Filas omitidas: " + omitidas,
            "Resultado", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private Categoria buscarCategoria(String nombre) {
        if (nombre == null || nombre.isBlank()) return null;
        for (Categoria c : categorias) {
            if (c.getNombre().equalsIgnoreCase(nombre.trim())) return c;
        }
        return null;
    }

    private String celda(String[] fila, int col) {
        if (col < 0 || col >= fila.length || fila[col] == null) return "";
        return fila[col].trim();
    }

    /** Convierte texto monetario a número, tolerando $, separadores de miles y decimales. */
    private double parsearValor(String raw) {
        if (raw == null) return -1;
        String s = raw.replaceAll("[^0-9.,\\-]", "").trim();
        if (s.isEmpty()) return -1;

        boolean tienePunto = s.contains(".");
        boolean tieneComa = s.contains(",");

        if (tienePunto && tieneComa) {
            // El separador decimal es el que aparece más a la derecha
            if (s.lastIndexOf(',') > s.lastIndexOf('.')) {
                s = s.replace(".", "").replace(",", ".");   // formato 1.234,56
            } else {
                s = s.replace(",", "");                       // formato 1,234.56
            }
        } else if (tieneComa) {
            // Si hay exactamente 2 dígitos tras la coma → decimal; si no, miles
            int idx = s.lastIndexOf(',');
            if (s.length() - idx - 1 == 2) s = s.replace(",", ".");
            else s = s.replace(",", "");
        }

        try {
            return Math.abs(Double.parseDouble(s));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static final String[] FORMATOS_FECHA = {
        "yyyy-MM-dd", "dd/MM/yyyy", "MM/dd/yyyy", "dd-MM-yyyy",
        "yyyy/MM/dd", "dd/MM/yy", "d/M/yyyy", "yyyyMMdd"
    };

    /** Convierte una fecha de cualquier formato común al formato BD (yyyy-MM-dd). */
    private String parsearFecha(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String s = raw.trim();

        // Caso 1: número serial de Excel (días desde 1899-12-30)
        if (s.matches("\\d+(\\.\\d+)?")) {
            try {
                double serial = Double.parseDouble(s);
                if (serial > 59 && serial < 80000) {   // rango razonable de fechas
                    LocalDate base = LocalDate.of(1899, 12, 30);
                    return base.plusDays((long) serial).toString();
                }
            } catch (NumberFormatException ignored) {}
        }

        // Caso 2: probar formatos de texto conocidos
        for (String fmt : FORMATOS_FECHA) {
            try {
                LocalDate d = LocalDate.parse(s, DateTimeFormatter.ofPattern(fmt));
                return d.toString();
            } catch (Exception ignored) {}
        }

        // Caso 3: la parte inicial podría tener la fecha (ej "2024-01-15 10:30:00")
        if (s.length() >= 10) {
            try {
                LocalDate d = LocalDate.parse(s.substring(0, 10));
                return d.toString();
            } catch (Exception ignored) {}
        }
        return null;
    }
}
