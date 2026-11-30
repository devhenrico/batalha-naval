package batalhanaval;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

final class IndicadorFrota extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int LADO = 11;
    private static final int ESPACO = 4;
    private final int total; private int afundadas = 0;
    IndicadorFrota(int total) { this.total = total; setOpaque(false); setPreferredSize(new Dimension(total * (LADO + ESPACO) - ESPACO, LADO + 4)); }
    void setAfundadas(int afundadas) { this.afundadas = afundadas; repaint(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); Tema.suave(g2); int y = (getHeight() - LADO) / 2;
        for (int i = 0; i < total; i++) {
            Color c = i < afundadas ? Tema.VERMELHO : Tema.DESTAQUE;
            int alpha = i < afundadas ? 190 : 80;
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
            g2.fill(new RoundRectangle2D.Double(i * (LADO + ESPACO), y, LADO, LADO, 4, 4));
        }
        g2.dispose();
    }
}
