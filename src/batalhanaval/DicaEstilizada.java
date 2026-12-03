package batalhanaval;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.JToolTip;
import javax.swing.BorderFactory;

final class DicaEstilizada extends JToolTip {
    private static final long serialVersionUID = 1L;

    DicaEstilizada(JComponent componente) {
        setComponent(componente);
        setFont(Tema.fonte(java.awt.Font.PLAIN, 13));
        setForeground(Tema.TEXTO);
        setBackground(new Color(0x0B2134));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D)g.create();
        Tema.suave(p);
        int w = getWidth(), h = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Double(.5, .5, w - 1, h - 1, 10, 10);
        p.setPaint(new java.awt.GradientPaint(0, 0, new Color(17, 47, 70), 0, h, new Color(7, 24, 40)));
        p.fill(forma);
        p.setColor(new Color(Tema.DESTAQUE.getRed(), Tema.DESTAQUE.getGreen(), Tema.DESTAQUE.getBlue(), 145));
        p.draw(forma);
        p.dispose();
        super.paintComponent(g);
    }
}
