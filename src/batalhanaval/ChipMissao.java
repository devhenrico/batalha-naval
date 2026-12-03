package batalhanaval;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.JToolTip;

final class ChipMissao extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int ALTURA = 27;
    private static final int RAIO = 12;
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
        setMaximumSize(getPreferredSize());
        setMinimumSize(new Dimension(0, ALTURA));
    }
    @Override public JToolTip createToolTip() {
        return new DicaEstilizada(this);
    }
    @Override public Dimension getPreferredSize() {
        int larguraTexto;
        if (mostrarBolinha) {
            FontRenderContext contexto = new FontRenderContext(new AffineTransform(), true, true);
            Rectangle2D limites = fonte.createGlyphVector(contexto, texto).getVisualBounds();
            larguraTexto = 21 + (int)Math.ceil(limites.getMaxX()) + 9;
        } else {
            larguraTexto = getFontMetrics(fonte).stringWidth(texto) + 20;
        }
        return new Dimension(larguraTexto, ALTURA);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        Tema.suave(p);
        int w = getWidth(), h = getHeight();
        Shape forma = new RoundRectangle2D.Double(.75, .75, w-1.5, h-1.5, RAIO, RAIO);
        p.setPaint(new GradientPaint(0,0,new Color(acento.getRed(),acento.getGreen(),acento.getBlue(),37),
                0,h,new Color(acento.getRed(),acento.getGreen(),acento.getBlue(),9)));
        p.fill(forma);
        p.setColor(new Color(acento.getRed(),acento.getGreen(),acento.getBlue(),120));
        p.setStroke(new BasicStroke(1f));p.draw(forma);
        p.setColor(acento);p.setFont(fonte);
        FontMetrics m=p.getFontMetrics();
        int baseline=(h-m.getHeight())/2+m.getAscent();
        if (mostrarBolinha) {
            p.setColor(new Color(acento.getRed(),acento.getGreen(),acento.getBlue(),225));
            Rectangle2D limites=fonte.createGlyphVector(p.getFontRenderContext(),"H").getVisualBounds();
            int y=(int)Math.round(baseline+limites.getCenterY()-3);
            p.fillOval(8,y,6,6);
        }
        p.setColor(acento);
        int tx=mostrarBolinha?21:(w-m.stringWidth(texto))/2;
        p.drawString(texto,tx,baseline);
        p.dispose();
    }
}
