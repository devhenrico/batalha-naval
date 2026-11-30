package batalhanaval;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

final class ChipMissao extends JComponent {
    private static final long serialVersionUID = 1L;
    private final String texto;
    private final Color acento;
    private final boolean mostrarBolinha;
    private final Font fonte = Tema.fonte(Font.BOLD, 10);

    ChipMissao(String texto, Color acento) {
        this(texto, acento, true);
    }

    ChipMissao(String texto, Color acento, boolean mostrarBolinha) {
        this.texto = texto;
        this.acento = acento;
        this.mostrarBolinha = mostrarBolinha;
        setOpaque(false);
        setToolTipText(texto);
    }
    @Override public Dimension getPreferredSize() {
        FontMetrics m = getFontMetrics(fonte);
        return new Dimension(m.stringWidth(texto) + (mostrarBolinha ? 40 : 24), 27);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        Tema.suave(p);
        int w = getWidth(), h = getHeight();
        Shape forma = new RoundRectangle2D.Double(.75, .75, w-1.5, h-1.5, 12, 12);
        p.setPaint(new GradientPaint(0,0,new Color(acento.getRed(),acento.getGreen(),acento.getBlue(),37),
                0,h,new Color(acento.getRed(),acento.getGreen(),acento.getBlue(),9)));
        p.fill(forma);
        p.setColor(new Color(acento.getRed(),acento.getGreen(),acento.getBlue(),120));
        p.setStroke(new BasicStroke(1f));p.draw(forma);
        p.setColor(acento);p.setFont(fonte);
        FontMetrics m=p.getFontMetrics();
        if (mostrarBolinha) {
            p.setColor(new Color(acento.getRed(),acento.getGreen(),acento.getBlue(),225));
            p.fillOval(12,(h-7)/2,7,7);
        }
        p.setColor(acento);
        int tx=mostrarBolinha?28:(w-m.stringWidth(texto))/2;
        p.drawString(texto,tx,(h-m.getHeight())/2+m.getAscent());
        p.dispose();
    }
}
