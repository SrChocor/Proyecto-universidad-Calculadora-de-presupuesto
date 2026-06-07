package view;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicProgressBarUI;


public class BarraCategoriaUI extends BasicProgressBarUI {

    private static final Color TRACK = new Color(224, 224, 224); 
    private static final int ARC = 6;                            

    @Override
    protected void paintDeterminate(Graphics g, JComponent c) {
        if (!(g instanceof Graphics2D)) {
            super.paintDeterminate(g, c);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Insets b = progressBar.getInsets();
        int w = progressBar.getWidth() - (b.right + b.left);
        int h = progressBar.getHeight() - (b.top + b.bottom);
        if (w <= 0 || h <= 0) {
            g2.dispose();
            return;
        }

        g2.setColor(TRACK);
        g2.fillRoundRect(b.left, b.top, w, h, ARC, ARC);

        int amountFull = getAmountFull(b, w, h);
        if (amountFull > 0) {
            g2.setColor(progressBar.getForeground());
            g2.fillRoundRect(b.left, b.top, amountFull, h, ARC, ARC);
        }

        // El % se pinta siempre: isStringPainted puede llegar en false en barras dinámicas.
        pintarTexto(g2, b, w, h, amountFull);

        g2.dispose();
    }

    /** Dibuja el porcentaje centrado, con color contrastante según el relleno. */
    private void pintarTexto(Graphics2D g2, Insets b, int w, int h, int amountFull) {
        String texto = progressBar.getString();
        if (texto == null || texto.isEmpty()) {
            // Respaldo: calcular el porcentaje a partir del valor de la barra
            texto = progressBar.getValue() + "%";
        }

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(progressBar.getFont());
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(texto);
        int tx = b.left + (w - tw) / 2;
        int ty = b.top + (h - fm.getHeight()) / 2 + fm.getAscent();

        // 1) Texto sobre la zona vacía (track gris claro) → gris oscuro
        g2.setColor(getSelectionBackground());
        g2.drawString(texto, tx, ty);

        // 2) Texto sobre la zona rellena → color contrastante, recortado al relleno
        if (amountFull > 0) {
            Graphics2D gf = (Graphics2D) g2.create();
            gf.clipRect(b.left, b.top, amountFull, h);
            gf.setColor(getSelectionForeground());
            gf.drawString(texto, tx, ty);
            gf.dispose();
        }
    }

    /** Color del texto sobre la zona RELLENA (color de la categoría). */
    @Override
    protected Color getSelectionForeground() {
        return esColorOscuro(progressBar.getForeground())
            ? Color.WHITE : new Color(33, 33, 33);
    }

    /** Color del texto sobre la zona VACÍA (track gris claro). */
    @Override
    protected Color getSelectionBackground() {
        return new Color(51, 51, 51);
    }

    /** Determina si un color es oscuro según su luminancia percibida. */
    private boolean esColorOscuro(Color color) {
        if (color == null) return false;
        double lum = 0.299 * color.getRed()
                   + 0.587 * color.getGreen()
                   + 0.114 * color.getBlue();
        return lum < 140;
    }
}
