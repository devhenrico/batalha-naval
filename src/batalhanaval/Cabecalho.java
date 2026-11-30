package batalhanaval;

import java.awt.*;
import java.awt.geom.Line2D;
import javax.swing.*;

final class Cabecalho extends JPanel {
    private static final long serialVersionUID = 1L;
    Cabecalho(String subtitulo, JComponent... acoes) {
        setOpaque(false);
        setLayout(new BorderLayout(8, 0));
        setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));

        JLabel nome = Tema.rotulo("Batalha Naval", Font.BOLD, 17, Tema.TEXTO);
        JLabel sub = Tema.rotulo(subtitulo.toUpperCase(), Font.PLAIN, 12, Tema.TEXTO_SUAVE);
        sub.setBorder(BorderFactory.createEmptyBorder(2, 8, 0, 0));

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        esquerda.setOpaque(false);
        esquerda.add(new JLabel(Icones.logo(26, Tema.DESTAQUE)));
        esquerda.add(nome);
        esquerda.add(sub);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        direita.setOpaque(false);
        for (JComponent a : acoes) direita.add(a);

        add(esquerda, BorderLayout.WEST);
        add(direita, BorderLayout.EAST);
    }
    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D p=(Graphics2D)g.create();
        Tema.suave(p);
        int h=getHeight()-1,w=getWidth();
        p.setColor(new Color(106,173,231,45));
        p.drawLine(0,h,w,h);
        p.setStroke(new BasicStroke(2f));
        p.setColor(new Color(103,196,253,170));
        p.drawLine(0,h,Math.min(76,w),h);
        p.setStroke(new BasicStroke(1f));
        p.setColor(new Color(79,243,208,90));
        p.draw(new Line2D.Double(84,h,122,h));
        p.dispose();
    }
}
