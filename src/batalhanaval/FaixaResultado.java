package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.JComponent;
import javax.swing.Timer;

final class FaixaResultado extends JComponent {
    private static final long serialVersionUID = 1L;
    private final boolean venceu;
    private final Timer animacao=new Timer(45,e->{if(isShowing())repaint();});
    private long inicio=System.nanoTime();
    FaixaResultado(boolean venceu) {
        this.venceu=venceu;
        setOpaque(false);setAlignmentX(CENTER_ALIGNMENT);
        setPreferredSize(new Dimension(560,178));
        setMaximumSize(new Dimension(560,178));
    }
    @Override public void addNotify(){super.addNotify();inicio=System.nanoTime();animacao.start();}
    @Override public void removeNotify(){animacao.stop();super.removeNotify();}
    @Override protected void paintComponent(Graphics g){
        Graphics2D p=(Graphics2D)g.create();Tema.suave(p);
        int w=getWidth(),h=getHeight();double t=(System.nanoTime()-inicio)/1e9;
        Color cor=venceu?Tema.DESTAQUE:Tema.VERMELHO;
        Shape forma=new RoundRectangle2D.Double(.7,.7,w-1.4,h-1.4,19,19);
        p.setPaint(new GradientPaint(0,0,venceu?new Color(9,46,64):new Color(43,22,42),w,h,new Color(4,18,34)));
        p.fill(forma);p.setClip(forma);
        p.setPaint(new RadialGradientPaint(new Point2D.Double(w*.76,h*.38),w*.43f,
                new float[]{0f,.35f,1f},new Color[]{
                new Color(cor.getRed(),cor.getGreen(),cor.getBlue(),65),
                new Color(cor.getRed(),cor.getGreen(),cor.getBlue(),14),new Color(0,0,0,0)}));
        p.fillRect(0,0,w,h);
        p.setStroke(new BasicStroke(.8f));p.setColor(new Color(130,206,245,21));
        for(int x=14;x<w;x+=29)p.drawLine(x,0,x,h);
        for(int y=14;y<h;y+=29)p.drawLine(0,y,w,y);
        double cx=w*.77,cy=h*.56;
        p.setColor(new Color(cor.getRed(),cor.getGreen(),cor.getBlue(),70));
        for(int k=0;k<5;k++) {
            double raio=28+k*29;
            p.draw(new Ellipse2D.Double(cx-raio,cy-raio,2*raio,2*raio));
        }
        double a=t*.65;
        p.setColor(new Color(cor.getRed(),cor.getGreen(),cor.getBlue(),35));
        p.fill(new Arc2D.Double(cx-154,cy-154,308,308,-Math.toDegrees(a),39,Arc2D.PIE));
        p.setColor(new Color(cor.getRed(),cor.getGreen(),cor.getBlue(),120));
        p.setStroke(new BasicStroke(1.5f));
        p.draw(new Line2D.Double(cx,cy,cx+Math.cos(a)*150,cy+Math.sin(a)*150));
        for(int i=0;i<27;i++) {
            double px=w*.44+(i*67)%w*.59;
            double py=12+(i*31)%h*.89;
            double r=.8+(i%3)*.5;
            int alpha=(int)(40+55*(1+Math.sin(t*.9+i*2.1))/2);
            p.setColor(new Color(cor.getRed(),cor.getGreen(),cor.getBlue(),alpha));
            p.fill(new Ellipse2D.Double(px-r,py-r,r*2,r*2));
        }
        Graphics2D navio=(Graphics2D)p.create();
        navio.translate(cx-91,cy-23);navio.rotate(-.18,91,23);
        ArteFrota.desenharNavio(navio,TipoEmbarcacao.PORTA_AVIOES,37);
        navio.dispose();
        if(!venceu){
            p.setColor(new Color(255,102,73,145));p.setStroke(new BasicStroke(3.3f));
            p.draw(new Line2D.Double(cx-45,cy-23,cx+12,cy+25));
            p.draw(new Line2D.Double(cx+9,cy-26,cx-15,cy+13));
            for(int k=0;k<5;k++) {
                double xx=cx-20+k*11+Math.sin(t+k)*3,yy=cy-13-k*12;
                p.setColor(new Color(16,28,36,105-k*13));
                p.fill(new Ellipse2D.Double(xx-13,yy-10,26+k*3,21+k*3));
            }
        }
        p.setFont(Tema.fonte(Font.BOLD,11));p.setColor(cor);
        p.drawString("COMANDO ATLÂNTICO  /  DEBRIEFING",21,30);
        p.setColor(new Color(cor.getRed(),cor.getGreen(),cor.getBlue(),130));
        p.draw(new Line2D.Double(21,42,278,42));
        p.setFont(Tema.fonte(Font.BOLD,24));p.setColor(Tema.TEXTO);
        p.drawString(venceu?"MISSÃO CONCLUÍDA":"MISSÃO FRACASSADA",21,79);
        p.setFont(Tema.fonte(Font.PLAIN,13));p.setColor(Tema.TEXTO_SUAVE);
        p.drawString(venceu?"Frota inimiga completamente neutralizada":"Alvos remanescentes no campo de operações",21,101);
        String etiqueta = venceu ? "SETOR SOB CONTROLE" : "OPERAÇÃO INTERROMPIDA";
        p.setFont(Tema.fonte(Font.BOLD,11));
        FontMetrics metrica = p.getFontMetrics();
        int badgeX = 19, badgeY = 126, badgeH = 27;
        int badgeLargura = 12 + 7 + 9 + metrica.stringWidth(etiqueta) + 12;
        p.setColor(new Color(cor.getRed(),cor.getGreen(),cor.getBlue(),32));
        p.fill(new RoundRectangle2D.Double(badgeX,badgeY,badgeLargura,badgeH,9,9));
        p.setColor(cor);
        p.fill(new Ellipse2D.Double(badgeX+12,badgeY+(badgeH-7)/2.0,7,7));
        int baseline = badgeY + (badgeH-metrica.getHeight())/2 + metrica.getAscent();
        p.drawString(etiqueta,badgeX+28,baseline);
        p.setClip(null);p.setColor(new Color(cor.getRed(),cor.getGreen(),cor.getBlue(),125));
        p.setStroke(new BasicStroke(1.3f));p.draw(forma);
        p.setStroke(new BasicStroke(2.2f));p.draw(new Line2D.Double(16,1,190,1));
        p.dispose();
    }
}
