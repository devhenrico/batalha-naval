package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.JComponent;
import javax.swing.Timer;

final class SinalMaritimo extends JComponent {
    private static final long serialVersionUID = 1L;
    private final long inicio=System.nanoTime();
    private final Timer timer=new Timer(55,e->{ if(isShowing())repaint(); });
    SinalMaritimo(){setPreferredSize(new Dimension(122,38));setOpaque(false);}
    @Override public void addNotify(){super.addNotify();timer.start();}
    @Override public void removeNotify(){timer.stop();super.removeNotify();}
    @Override protected void paintComponent(Graphics g){
        Graphics2D p=(Graphics2D)g.create(); Tema.suave(p);
        int w=getWidth(),h=getHeight();
        double t=(System.nanoTime()-inicio)/1e9;
        p.setPaint(new GradientPaint(0,0,new Color(29,92,118,74),w,h,new Color(15,46,59,18)));
        p.fill(new RoundRectangle2D.Double(1,2,w-3,h-5,15,15));
        p.setColor(new Color(108,171,226,51));
        p.draw(new RoundRectangle2D.Double(1,2,w-3,h-5,15,15));
        for(int k=0;k<3;k++){
            Path2D onda=new Path2D.Double();
            double mid=19 + k*2;
            for(int x=17;x<104;x+=2){
                double y=mid + Math.sin(x*.093-t*1.24 + k*.58)*(k==0?4.2:2.7);
                if(x==17) onda.moveTo(x,y);else onda.lineTo(x,y);
            }
            p.setStroke(new BasicStroke(k==0?2f:1f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            p.setColor(k==0?new Color(102,184,255,185):k==1?new Color(79,243,208,150):new Color(255,189,112,88));
            p.draw(onda);
        }
        int raio=(int)(2.6+1.5*(.5+.5*Math.sin(t*3.1)));
        p.setColor(Tema.AMBAR);p.fill(new Ellipse2D.Double(106-raio,19-raio,raio*2,raio*2));
        p.dispose();
    }
}
