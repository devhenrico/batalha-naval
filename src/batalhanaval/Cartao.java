package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

final class Cartao extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int RAIO = 20;
    private boolean realce = false;
    private Color acento = Tema.AZUL_CLARO;
    private boolean alturaFixa = false;
    Cartao(int margem) {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(margem, margem, margem, margem));
    }
    void setAcento(Color cor) { acento=cor; repaint(); }
    void setRealce(boolean realce) { this.realce = realce; repaint(); }
    void fixarAltura() { alturaFixa = true; }
    @Override public Dimension getMaximumSize() {
        return alturaFixa ? new Dimension(Integer.MAX_VALUE, getPreferredSize().height) : new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D)g.create();
        Tema.suave(p);
        int w=getWidth(),h=getHeight();
        if(w<4||h<4) { p.dispose(); return; }
        Shape forma = new RoundRectangle2D.Double(.6,.6,w-1.2,h-1.2,RAIO,RAIO);
        p.setPaint(new GradientPaint(0,0,new Color(14,37,62,232),0,h,new Color(7,23,40,246)));
        p.fill(forma);
        p.setClip(forma);
        p.setPaint(new GradientPaint(0,0,new Color(140,220,255,34),0,90,new Color(0,0,0,0)));
        p.fillRect(0,0,w,100);
        p.setColor(new Color(100,170,240,12));
        for(int y=18;y<h;y+=34) p.drawLine(16,y,w-16,y);
        p.setClip(null);
        p.setStroke(new BasicStroke(realce?1.8f:1.05f));
        p.setColor(realce?Tema.DESTAQUE:new Color(90,156,206,82));
        p.draw(forma);
        p.setColor(new Color(acento.getRed(), acento.getGreen(), acento.getBlue(), realce?185:98));
        p.setStroke(new BasicStroke(2f));
        p.draw(new Line2D.Double(18,1, Math.min(120,w-18),1));
        final int inset=10, trecho=17;
        int esq=inset, dir=w-inset, cima=inset, baixo=h-inset;
        p.setStroke(new BasicStroke(1.15f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        p.setColor(new Color(acento.getRed(),acento.getGreen(),acento.getBlue(),realce?95:48));
        if (w>65 && h>65) {
            p.drawLine(esq,cima,esq+trecho,cima); p.drawLine(esq,cima,esq,cima+trecho);
            p.drawLine(dir-trecho,cima,dir,cima); p.drawLine(dir,cima,dir,cima+trecho);
            p.drawLine(esq,baixo-trecho,esq,baixo); p.drawLine(esq,baixo,esq+trecho,baixo);
            p.drawLine(dir-trecho,baixo,dir,baixo); p.drawLine(dir,baixo-trecho,dir,baixo);
        }
        p.dispose();
        super.paintComponent(g);
    }
}
