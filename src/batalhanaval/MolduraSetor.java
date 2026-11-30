package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

final class MolduraSetor extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Timer pulso;
    private long inicio = System.nanoTime();

    MolduraSetor(int tamanho) { this(tamanho, false); }

    MolduraSetor(int tamanho, boolean compacto) {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(0,0,7,7));
        setOpaque(false);
        pulso = new Timer(75, e -> { if (isShowing()) repaint(); });
    }

    @Override public void addNotify() { super.addNotify(); pulso.start(); }
    @Override public void removeNotify() { pulso.stop(); super.removeNotify(); }

    private Rectangle gradeReal() {
        if (getComponentCount() == 0) return null;
        Component painel = getComponent(0);
        if (!(painel instanceof JPanel)) return null;
        JPanel grade = (JPanel)painel;
        if (!(grade.getLayout() instanceof BorderLayout)) return null;
        Component casas = ((BorderLayout)grade.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (casas == null || casas.getWidth() <= 0 || casas.getHeight() <= 0) return null;
        return SwingUtilities.convertRectangle(grade, casas.getBounds(), this);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D)g.create();
        Tema.suave(p);
        int w=getWidth(),h=getHeight();
        if(w<80||h<80){p.dispose();return;}
        double t=(System.nanoTime()-inicio)/1.0e9;

        p.setPaint(new GradientPaint(0,0,new Color(10,35,55,88),0,h,new Color(4,20,35,35)));
        p.fill(new RoundRectangle2D.Double(0,0,w,h,18,18));

        p.setColor(new Color(38,145,200,28));
        p.setStroke(new BasicStroke(1f));
        for(int n=0;n<6;n++){
            double r=90+n*42;
            double cx=w*.52+Math.sin(n*.7)*27, cy=h*.53;
            p.draw(new Ellipse2D.Double(cx-r,cy-r*.68,r*2,r*1.36));
        }

        p.setColor(new Color(102,192,239,26));
        for(int i=22;i<w;i+=44) {p.drawLine(i,0,i,Math.min(h,10));p.drawLine(i,h-11,i,h-1);}
        for(int i=22;i<h;i+=44) {p.drawLine(0,i,10,i);p.drawLine(w-11,i,w-1,i);}

        Rectangle grade = gradeReal();
        if (grade != null) {
            int gx = grade.x;
            int gy = grade.y;
            int gw = grade.width;
            int gh = grade.height;
            int folga=4, braco=20;
            int x0=gx-folga, x1=gx+gw+folga;
            int y0=gy-folga, y1=gy+gh+folga;
            p.setStroke(new BasicStroke(1f));
            p.setColor(new Color(100,186,228,41));
            p.drawRect(x0,y0,x1-x0,y1-y0);
            p.setStroke(new BasicStroke(1.8f,BasicStroke.CAP_SQUARE,BasicStroke.JOIN_MITER));
            p.setColor(new Color(105,205,251,172));
            p.drawLine(x0,y0,x0+braco,y0); p.drawLine(x0,y0,x0,y0+braco);
            p.drawLine(x1-braco,y0,x1,y0); p.drawLine(x1,y0,x1,y0+braco);
            p.drawLine(x0,y1-braco,x0,y1); p.drawLine(x0,y1,x0+braco,y1);
            p.drawLine(x1-braco,y1,x1,y1); p.drawLine(x1,y1-braco,x1,y1);
            int regua=gy-PainelGrade.ALTURA_LETRAS-5;
            p.setColor(new Color(92,173,218,37));
            p.setStroke(new BasicStroke(1f));
            p.drawLine(gx,regua,gx+gw,regua);
        } else {
            int a=24;
            p.setStroke(new BasicStroke(1.6f));
            p.setColor(new Color(89,189,232,92));
            p.drawLine(a,a,a+26,a); p.drawLine(a,a,a,a+26);
            p.drawLine(w-a,a,w-a-26,a); p.drawLine(w-a,a,w-a,a+26);
            p.drawLine(a,h-a,a+26,h-a); p.drawLine(a,h-a,a,h-a-26);
            p.drawLine(w-a,h-a,w-a-26,h-a); p.drawLine(w-a,h-a,w-a,h-a-26);
        }

        int linha=(int)((t*42)%Math.max(1,h));
        p.setPaint(new GradientPaint(0,linha-8,new Color(76,222,216,0),0,linha+8,new Color(76,222,216,32)));
        p.fillRect(0,linha-8,w,16);
        p.dispose();
        super.paintComponent(g);
    }
}
