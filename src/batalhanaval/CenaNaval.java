package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

final class CenaNaval extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Timer timer = new Timer(50, e -> {if(isShowing()) repaint();});
    private long inicio = System.nanoTime();
    CenaNaval(){setOpaque(false);setLayout(new BorderLayout());}
    @Override public void addNotify(){super.addNotify();timer.start();}
    @Override public void removeNotify(){timer.stop();super.removeNotify();}
    @Override protected void paintComponent(Graphics g){
        Graphics2D p=(Graphics2D)g.create();Tema.suave(p);
        int w=getWidth(),h=getHeight();
        Shape rect=new RoundRectangle2D.Double(.5,.5,w-1,h-1,18,18);
        p.setPaint(new GradientPaint(0,0,Tema.DECK,w,h,Tema.DETALHE));
        p.fill(rect);p.setClip(rect);
        double t=(System.nanoTime()-inicio)/1.0e9;
        p.setPaint(new RadialGradientPaint(new Point2D.Double(w*.79,h*.42),(float)Math.max(w*.35,220),
                new float[]{0,.48f,1},new Color[]{new Color(62,150,232,62),
                        new Color(24,101,173,25),new Color(0,0,0,0)}));
        p.fillRect(0,0,w,h);
        p.setStroke(new BasicStroke(.8f));
        for(int x=20;x<w;x+=28){p.setColor(new Color(145,193,244,x%112==20?24:10));p.drawLine(x,0,x,h);}
        for(int y=20;y<h;y+=28){p.setColor(new Color(145,193,244,y%112==20?21:10));p.drawLine(0,y,w,y);}
        for(int k=0;k<7;k++){
            double yy=28+k*35,offset=Math.sin(t*.48+k)*7;
            Path2D onda=new Path2D.Double();onda.moveTo(w*.45,yy);
            for(int x=(int)(w*.45);x<w;x+=16){onda.lineTo(x,yy+Math.sin(x*.021+k*.84+t*.42)*4+offset);}
            p.setStroke(new BasicStroke(.8f));p.setColor(new Color(94,175,250,21));p.draw(onda);
        }
        double cx=w*.755,cy=h*.48;
        p.setColor(new Color(74,224,194,35));p.setStroke(new BasicStroke(1.2f));
        for(int r=54;r<350;r+=50)p.draw(new Ellipse2D.Double(cx-r,cy-r,2*r,2*r));
        p.setColor(new Color(94,223,202,40));p.draw(new Line2D.Double(cx,0,cx,h));
        p.draw(new Line2D.Double(w*.47,cy,w,cy));
        double a=t*.53;
        p.setColor(new Color(53,246,196,16));
        p.fill(new Arc2D.Double(cx-300,cy-300,600,600,-Math.toDegrees(a),29,Arc2D.PIE));
        p.setColor(new Color(94,245,215,98));p.setStroke(new BasicStroke(1.5f));
        p.draw(new Line2D.Double(cx,cy,cx+Math.cos(a)*290,cy+Math.sin(a)*290));
        p.setStroke(new BasicStroke(2.3f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        for(int k=0;k<4;k++) {
            double yy=cy-7+k*7;
            Path2D rastro=new Path2D.Double();
            rastro.moveTo(w*.68,yy);
            for(int x=(int)(w*.68);x<w*.93;x+=13)
                rastro.lineTo(x,yy+Math.sin(x*.024+t*1.4+k)*2.2);
            p.setColor(new Color(109,236,227,Math.max(8,44-k*8)));
            p.draw(rastro);
        }
        desenharUnidade(p,TipoEmbarcacao.PORTA_AVIOES,cx+12,cy-8,50,-.31,t,0);
        desenharUnidade(p,TipoEmbarcacao.DESTROIER,w*.88,h*.80,18,-.31,t,2);
        desenharUnidade(p,TipoEmbarcacao.SUBMARINO,w*.58,h*.80,39,-.31,t,1);
        marcador(p,w*.56,h*.28,"S-031",t);
        marcador(p,w*.925,h*.34,"S-084",t+1);
        p.setFont(Tema.fonte(Font.BOLD,10));
        p.setColor(new Color(170,211,250,212));
        p.drawString("FROTA DO ATLÂNTICO // PORTA-AVIÕES 05",(int)(w*.58),h-17);
        p.drawString("VARREDURA EM CURSO",w-158,25);

        p.setClip(null);p.dispose();
        super.paintComponent(g);
    }
    private void marcador(Graphics2D g,double x,double y,String nome,double t){
        double pulso=2+Math.sin(t*2.2)*1.5;
        g.setColor(new Color(84,241,211,74));g.setStroke(new BasicStroke(1));
        g.draw(new Ellipse2D.Double(x-8-pulso,y-8-pulso,16+2*pulso,16+2*pulso));
        g.setColor(new Color(115,242,218,190));g.fill(new Ellipse2D.Double(x-2,y-2,4,4));
        g.setFont(Tema.fonte(Font.BOLD,9));g.drawString(nome,(int)x+11,(int)y+4);
    }
    private void desenharUnidade(Graphics2D g,TipoEmbarcacao tipo,double x,double y,int s,double rot,double t,int ordem){
        Graphics2D n=(Graphics2D)g.create();n.translate(x,y);n.rotate(rot);
        int compr=tipo.getTamanho();double w=compr*s;
        for(int k=0;k<5;k++){
            n.setColor(new Color(117,238,223,Math.max(6,48-k*9)));
            n.setStroke(new BasicStroke(1.2f));
            double margem=k*6+5;
            n.draw(new RoundRectangle2D.Double(-w*.5-margem,-s*.5-margem,w+2*margem,s+2*margem,28,28));
        }
        n.setColor(new Color(0,0,0,98));
        n.fill(new RoundRectangle2D.Double(-w*.5+3,-s*.5+8,w,s,18,18));
        n.translate(-w*.5,-s*.5);
        ArteFrota.desenharNavio(n,tipo,s);
        n.dispose();
    }
}
