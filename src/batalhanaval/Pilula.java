package batalhanaval;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

final class Pilula extends JComponent {
    private static final long serialVersionUID = 1L;
    private final Font fonte = Tema.fonte(Font.BOLD, 13);
    private String texto = " "; private Color fundo = Tema.AZUL; private Color corTexto = Color.WHITE; private final int larguraMinima;
    Pilula(int larguraMinima) { this.larguraMinima = larguraMinima; setOpaque(false); }
    void set(String texto, Color fundo, Color corTexto) { this.texto = texto; this.fundo = fundo; this.corTexto = corTexto; revalidate(); repaint(); }
    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(fonte);
        return new Dimension(Math.max(larguraMinima, fm.stringWidth(texto) + 56), fm.getHeight() + 14);
    }
    @Override public Dimension getMaximumSize() { return getPreferredSize(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); Tema.suave(g2);
        int w = getWidth(), h = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Double(.5, .5, w-1, h-1, h, h);
        g2.setColor(new Color(fundo.getRed(), fundo.getGreen(), fundo.getBlue(), 42));
        g2.fill(forma);
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(fundo.getRed(), fundo.getGreen(), fundo.getBlue(), 150));
        g2.draw(forma);
        int cy = h / 2;
        g2.setColor(new Color(fundo.getRed(), fundo.getGreen(), fundo.getBlue(), 38));
        g2.fill(new java.awt.geom.Ellipse2D.Double(9, cy-8, 16, 16));
        g2.setColor(new Color(fundo.getRed(), fundo.getGreen(), fundo.getBlue(), 190));
        g2.draw(new java.awt.geom.Ellipse2D.Double(12, cy-5, 10, 10));
        g2.setColor(fundo);
        g2.fill(new java.awt.geom.Ellipse2D.Double(15, cy-2, 4, 4));
        g2.setFont(fonte); g2.setColor(corTexto); FontMetrics fm = g2.getFontMetrics();
        int x = (w-fm.stringWidth(texto))/2;
        g2.drawString(texto, x, (h-fm.getHeight())/2 + fm.getAscent());
        g2.dispose();
    }
}
