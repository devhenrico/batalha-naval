package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

final class EfeitosCombate extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final double DURACAO=1_120_000_000.0;
    private final JFrame janela;
    private final Timer timer;
    private long inicio;
    private int px,py,origemX,origemY;
    private Resultado.Tipo tipo=Resultado.Tipo.AGUA;
    EfeitosCombate(JFrame j){
        janela=j;setOpaque(false);
        timer=new Timer(16,e->{
            if(System.nanoTime()-inicio>DURACAO){((Timer)e.getSource()).stop();setVisible(false);}
            else repaint();
        });
        janela.setGlassPane(this);setVisible(false);
    }
    void cancelar(){timer.stop();setVisible(false);}
    @Override public boolean contains(int x,int y){return false;}
    void disparar(Component casa,Resultado.Tipo tipo){
        if(!casa.isShowing()||!janela.isShowing())return;
        Point p=SwingUtilities.convertPoint(casa,casa.getWidth()/2,casa.getHeight()/2,this);
        px=p.x;py=p.y;
        origemX=Math.min(getWidth()-42,px+Math.min(180,getWidth()*.22>0?(int)(getWidth()*.22):120));
        origemY=Math.max(38,py-115);
        this.tipo=tipo;inicio=System.nanoTime();
        setVisible(true);timer.restart();repaint();
    }
    @Override protected void paintComponent(Graphics g){
        Graphics2D p=(Graphics2D)g.create();Tema.suave(p);
        double t=Math.min(1,(System.nanoTime()-inicio)/DURACAO);
        boolean agua=tipo==Resultado.Tipo.AGUA;
        boolean afundou=tipo==Resultado.Tipo.AFUNDOU;
        Color base=agua?new Color(137,225,247):afundou?new Color(255,106,96):new Color(255,199,111);
        double travar=Math.min(1,t/.20);
        if(t>.27 && t<.57) {
            float pulso=(float)(Math.sin(Math.PI*Math.min(1,(t-.27)/.30)));
            p.setColor(new Color(base.getRed(),base.getGreen(),base.getBlue(),(int)(23*pulso)));
            p.fillRect(0,0,getWidth(),getHeight());
            p.setColor(new Color(base.getRed(),base.getGreen(),base.getBlue(),(int)(120*pulso)));
            p.setStroke(new BasicStroke(2.6f));
            p.draw(new RoundRectangle2D.Double(5,5,getWidth()-10,getHeight()-10,15,15));
        }
        if(t<.38){
            double raio=31-13*travar;
            p.setColor(new Color(101,247,223,(int)(Math.min(1,(.38-t)*7)*220)));
            p.setStroke(new BasicStroke(1.65f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            int d=(int)raio;
            for(int lado=0;lado<4;lado++){
                double ang=lado*Math.PI/2;
                Graphics2D q=(Graphics2D)p.create();q.translate(px,py);q.rotate(ang);
                q.draw(new Line2D.Double(-d,-d,-d+12,-d));
                q.draw(new Line2D.Double(-d,-d,-d,-d+12));q.dispose();
            }
            p.setStroke(new BasicStroke(1f));p.draw(new Ellipse2D.Double(px-9,py-9,18,18));
            p.draw(new Line2D.Double(px-18,py,px-5,py));p.draw(new Line2D.Double(px+5,py,px+18,py));
            if(t>.13){
                double q=(t-.13)/.25;q=Math.max(0,Math.min(1,q));q=q*q*(3-2*q);
                double bx=origemX+(px-origemX)*q,by=origemY+(py-origemY)*q;
                p.setStroke(new BasicStroke(4,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                p.setColor(new Color(72,231,241,(int)(160*(1-q*.55))));
                p.draw(new Line2D.Double(origemX,origemY,bx,by));
                p.setColor(new Color(224,255,253,240));
                p.fill(new Ellipse2D.Double(bx-3,by-3,6,6));
            }
        }
        if(t>.30){
            double impacto=(t-.30)/.70;
            double flash=Math.min(1,(t-.30)/.07)*Math.max(0,1-(t-.40)/.32);
            if(flash>0){
                double rf=20+40*(t-.30);
                p.setPaint(new RadialGradientPaint(new Point2D.Double(px,py),(float)rf,
                        new float[]{0,.22f,.58f,1},new Color[]{
                        new Color(255,255,247,(int)(190*flash)),
                        new Color(base.getRed(),base.getGreen(),base.getBlue(),(int)(120*flash)),
                        new Color(base.getRed(),base.getGreen(),base.getBlue(),(int)(40*flash)),
                        new Color(0,0,0,0)}));
                p.fill(new Ellipse2D.Double(px-rf,py-rf,2*rf,2*rf));
            }
            if(afundou && impacto>.12) {
                double fase=(impacto-.12)/.88;
                double raio=24+fase*122;
                int alpha=(int)(105*Math.max(0,1-fase));
                p.setColor(new Color(255,105,82,alpha));
                p.setStroke(new BasicStroke(3f));
                p.draw(new Arc2D.Double(px-raio,py-raio*.50,raio*2,raio,10,340,Arc2D.OPEN));
                p.setColor(new Color(194,234,239,alpha/2));
                p.fill(new Ellipse2D.Double(px-raio*.9,py-4-fase*24,raio*1.8,8+fase*10));
            }
            for(int k=0;k<2;k++) {
                double fase=Math.max(0,impacto-k*.15);
                double alcance=17+fase*(agua?130:160);
                int alfa=Math.max(0,(int)(155*(1-fase)));
                p.setStroke(new BasicStroke(agua?2.1f:3.3f));
                p.setColor(new Color(base.getRed(),base.getGreen(),base.getBlue(),alfa));
                p.draw(new Ellipse2D.Double(px-alcance,py-alcance*.42,alcance*2,alcance*.84));
            }
            for(int i=0;i<3;i++){
                double fase=impacto-i*.12;
                if(fase<0)continue;
                double r=8+fase*(agua?82:103);
                int alfa=Math.max(0,(int)(195*Math.pow(Math.max(0,1-fase),1.5)));
                p.setColor(new Color(base.getRed(),base.getGreen(),base.getBlue(),alfa));
                p.setStroke(new BasicStroke((float)(2.2-i*.45)));
                p.draw(new Ellipse2D.Double(px-r,py-r,2*r,2*r));
            }
            int cnt=agua?24:34;
            for(int i=0;i<cnt;i++){
                double theta=i*2.39996323;
                double vel=.59+(i%7)*.095;
                double r=20+96*impacto*vel;
                double x=px+Math.cos(theta)*r;
                double y=py+Math.sin(theta)*r-(agua?12*Math.sin(impacto*Math.PI):27*impacto);
                int alfa=(int)(205*Math.pow(Math.max(0,1-impacto),1.3));
                double diam=(agua?4.3:6.3)*(1-impacto)+.8;
                p.setColor(agua?new Color(173,235,246,alfa):i%3==0?
                        new Color(255,222,161,alfa):new Color(255,115,72,alfa));
                p.fill(new Ellipse2D.Double(x-diam/2,y-diam/2,diam,diam));
                if(!agua&&i%4==0){
                    p.setStroke(new BasicStroke(1.2f));
                    p.draw(new Line2D.Double(x,y,x+Math.cos(theta)*7*(1-impacto),y+Math.sin(theta)*7*(1-impacto)));
                }
            }
            if(!agua){
                for (int i=0;i<16;i++) {
                    double ang=i*2.3999632+.32;
                    double alcance=(26+(i%5)*17)*impacto;
                    double sx=px+Math.cos(ang)*alcance;
                    double sy=py+Math.sin(ang)*alcance-45*impacto*impacto;
                    int alpha=(int)(220*Math.max(0,1-impacto));
                    p.setColor(i%3==0?new Color(255,246,190,alpha):new Color(255,119,57,alpha));
                    p.setStroke(new BasicStroke(i%4==0?2.5f:1.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                    p.draw(new Line2D.Double(sx,sy,sx-Math.cos(ang)*14*(1-impacto),sy-Math.sin(ang)*14*(1-impacto)));
                }
                for(int i=0;i<6;i++){
                    double a=Math.max(0,impacto-.08*i);
                    if(a<=0)continue;
                    double x=px+Math.sin(i*2.4)*9+a*7,y=py-7-45*a-i*5;
                    double d=12+26*a;
                    p.setColor(new Color(15,33,44,(int)(48*Math.max(0,1-a))));
                    p.fill(new Ellipse2D.Double(x-d/2,y-d/2,d,d));
                }
            }
        }
        if(t>.36&&t<.94){
            String texto=agua?"TIRO NA ÁGUA":afundou?"ALVO NEUTRALIZADO":"IMPACTO CONFIRMADO";
            double delta=(t-.36)/.58;
            p.setFont(Tema.fonte(Font.BOLD,12));FontMetrics m=p.getFontMetrics();
            int ww=m.stringWidth(texto);int x=px-ww/2,y=(int)(py-42-30*delta);
            int alfa=(int)(Math.min(1,(.94-t)*9)*220);
            p.setColor(new Color(6,21,30,Math.min(195,alfa)));p.fill(new RoundRectangle2D.Double(x-13,y-17,ww+26,26,9,9));
            p.setColor(new Color(base.getRed(),base.getGreen(),base.getBlue(),alfa));
            p.drawString(texto,x,y);
        }
        p.dispose();
    }
}
