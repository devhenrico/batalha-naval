package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

final class MarcadorDefesa extends JLabel {
    private static final long serialVersionUID = 1L;
    private boolean mirado;
    private long inicio;
    private final Timer timer=new Timer(55,e->{if(isShowing() && mirado)repaint();});
    MarcadorDefesa(){setOpaque(false);setHorizontalAlignment(SwingConstants.CENTER);}
    void mirar(){mirado=true;inicio=System.nanoTime();timer.start();repaint();}
    void pararMira(){mirado=false;timer.stop();repaint();}
    @Override public void removeNotify(){timer.stop();super.removeNotify();}
    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g);if(!mirado)return;
        Graphics2D p=(Graphics2D)g.create();Tema.suave(p);
        int w=getWidth(),h=getHeight();double t=(System.nanoTime()-inicio)/1e9;
        double pulso=(1+Math.sin(t*17))*.5;
        p.setColor(new Color(255,190,103,(int)(27+35*pulso)));
        p.fill(new RoundRectangle2D.Double(2,2,w-4,h-4,8,8));
        p.setColor(new Color(255,197,114,230));p.setStroke(new BasicStroke(2));
        int m=6,k=Math.max(7,w/4);
        p.drawLine(m,m,m+k,m);p.drawLine(m,m,m,m+k);
        p.drawLine(w-m,m,w-m-k,m);p.drawLine(w-m,m,w-m,m+k);
        p.drawLine(m,h-m,m+k,h-m);p.drawLine(m,h-m,m,h-m-k);
        p.drawLine(w-m,h-m,w-m-k,h-m);p.drawLine(w-m,h-m,w-m,h-m-k);
        p.draw(new Ellipse2D.Double(w*.5-7,h*.5-7,14,14));
        p.dispose();
    }
}
