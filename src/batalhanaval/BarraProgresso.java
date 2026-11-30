package batalhanaval;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

final class BarraProgresso extends JComponent {
    private static final long serialVersionUID = 1L;
    private double fracao = 1.0;
    private Color cor = Tema.VERDE;
    BarraProgresso() {
        setOpaque(false); setAlignmentX(LEFT_ALIGNMENT); setPreferredSize(new Dimension(100, 8)); setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
    }
    void set(double fracao, Color cor) { this.fracao = Math.max(0, Math.min(1, fracao)); this.cor = cor; repaint(); }
    static Color corMunicao(double percentual) {
        double f = Math.max(0.0, Math.min(1.0, percentual));
        if (f >= .5) return misturar(new Color(0xFFC571), new Color(0x45E2BF), (f-.5)*2);
        return misturar(new Color(0xFF666D), new Color(0xFFC571), f*2);
    }
    private static Color misturar(Color a, Color b, double f) {
        return new Color((int)Math.round(a.getRed()*(1-f)+b.getRed()*f),
                (int)Math.round(a.getGreen()*(1-f)+b.getGreen()*f),
                (int)Math.round(a.getBlue()*(1-f)+b.getBlue()*f));
    }
    void setMunicao(double fracao) { set(fracao, corMunicao(fracao)); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); Tema.suave(g2);
        int h = getHeight();
        g2.setColor(new Color(0x14304A));
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), h, h, h));
        g2.setColor(new Color(95,160,220,50)); g2.draw(new RoundRectangle2D.Double(.5, .5, getWidth()-1, h-1, h, h));
        double largura = getWidth() * fracao;
        if (largura > 0) {
            g2.setPaint(new GradientPaint(0,0,new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 220), (float)largura, 0, new Color(Math.min(255,(int)(cor.getRed()*.80+51)),
                            Math.min(255,(int)(cor.getGreen()*.80+51)),
                            Math.min(255,(int)(cor.getBlue()*.80+51)), 230)));
            g2.fill(new RoundRectangle2D.Double(0, 0, Math.max(largura, h), h, h, h));
        }
        g2.dispose();
    }
}
