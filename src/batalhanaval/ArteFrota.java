package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

final class ArteFrota {
    private static final Map<String, ImageIcon> CACHE = new HashMap<>();
    private static final Color CLARO = new Color(211,231,228);
    private static final Color CABINE = new Color(150,186,191);
    private ArteFrota() { }

    static ImageIcon icone(int casa, Embarcacao navio, int parte, int estado) {
        return icone(casa, navio.getTipo(), navio.isVertical(), parte, estado);
    }

    static synchronized ImageIcon icone(int casa, TipoEmbarcacao tipo, boolean vertical, int parte, int estado) {
        String chave = casa + ":" + tipo + ":" + vertical + ":" + parte + ":" + estado;
        ImageIcon salvo = CACHE.get(chave);
        if (salvo != null) return salvo;
        int escala = 2;
        int t = casa * escala;
        int len = tipo.getTamanho();
        BufferedImage arte = novo(len * t, t);
        Graphics2D g = arte.createGraphics();
        preparar(g); g.scale(escala, escala);
        desenharNavio(g, tipo, casa);
        g.dispose();

        BufferedImage casco = arte;
        if (vertical) {
            casco = novo(t, len * t);
            Graphics2D r = casco.createGraphics();
            preparar(r);
            r.translate(t, 0);
            r.rotate(Math.PI / 2);
            r.drawImage(arte, 0, 0, null);
            r.dispose();
        }
        int recorteX = vertical ? 0 : parte * t;
        int recorteY = vertical ? parte * t : 0;
        BufferedImage img = novo(t,t);
        Graphics2D p = img.createGraphics();preparar(p);
        p.scale(escala,escala);
        ImageIcon oceano = Icones.desconhecido(casa);
        oceano.paintIcon(null,p,0,0);
        p.scale(1.0/escala,1.0/escala);
        if (estado == 2) {
            p.setColor(new Color(27,12,21,82)); p.fillRoundRect(1,1,t-2,t-2,13,13);
        }
        p.drawImage(casco,0,0,t,t,recorteX,recorteY,recorteX+t,recorteY+t,null);
        if (estado == 1 || estado == 2) {
            double x = t*.54, y=t*.48, r=t*(estado==2?.23:.19);
            p.setColor(new Color(4,14,19,202)); p.fill(new Ellipse2D.Double(x-r,y-r,2*r,2*r));
            p.setPaint(new RadialGradientPaint(new Point2D.Double(x,y), (float)(r*1.5),
                    new float[]{0,.24f,.65f,1},new Color[]{new Color(255,231,176,235),
                            new Color(255,124,65,220),new Color(229,58,47,90),new Color(0,0,0,0)}));
            p.fill(new Ellipse2D.Double(x-r*1.6,y-r*1.6,3.2*r,3.2*r));
            p.setColor(new Color(250,233,203,222));p.setStroke(new BasicStroke(Math.max(1.4f,t*.025f)));
            p.draw(new Arc2D.Double(x-r*.88,y-r*.88,r*1.76,r*1.76,32,268,Arc2D.OPEN));
            if (estado == 2) {
                p.setColor(new Color(15,23,29,178));
                p.fill(new Ellipse2D.Double(x-r*1.06,y-r*1.14,2.1*r,.8*r));
                p.setColor(new Color(255,92,77,115));
                p.draw(new Line2D.Double(4,t-4,t-4,4));
            }
        }
        if (estado==3) {
            p.setColor(new Color(255,210,129,155));
            p.setStroke(new BasicStroke(Math.max(1.6f,t*.03f)));
            p.drawRoundRect(3,3,t-6,t-6,10,10);
        }
        p.dispose();
        ImageIcon resultado = new IconeNitido(img,casa);
        CACHE.put(chave,resultado);
        return resultado;
    }

    private static BufferedImage novo(int w,int h){return new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);}
    private static void preparar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
    }

    static void desenharNavio(Graphics2D g, TipoEmbarcacao tipo, int tamanhoCelula) {
        int l=tipo.getTamanho();
        double s=tamanhoCelula;
        Graphics2D p=(Graphics2D)g.create(); preparar(p);
        p.scale(s,s);
        double y0=tipo==TipoEmbarcacao.PORTA_AVIOES?.14:.23;
        double y1=1-y0;
        if(tipo==TipoEmbarcacao.SUBMARINO){y0=.31;y1=.69;}
        double a=.11,b=l-.11;
        for(int k=0;k<3;k++){
            double d=.035+k*.045;
            p.setStroke(new BasicStroke(.018f));
            p.setColor(new Color(128,227,225,55-k*13));
            p.draw(new Arc2D.Double(a-.1,y0-.13-d,l*.70,.32+d,-165,-140,Arc2D.OPEN));
            p.draw(new Arc2D.Double(a-.1,y1-.19,l*.70,.32+d,165,140,Arc2D.OPEN));
        }
        Path2D casco=new Path2D.Double();
        casco.moveTo(a+.15,y0);
        casco.lineTo(b-.43,y0);
        casco.quadTo(b-.18,y0+.035,b,.50);
        casco.quadTo(b-.18,y1-.035,b-.43,y1);
        casco.lineTo(a+.15,y1);
        casco.curveTo(a-.11,y1-.05,a-.13,y0+.05,a+.15,y0);
        casco.closePath();
        p.setColor(new Color(0,0,0,110));p.translate(.015,.05);p.fill(casco);p.translate(-.015,-.05);
        p.setPaint(new LinearGradientPaint(0f,(float)y0,0f,(float)y1,
                new float[]{0f,.18f,.49f,.83f,1f},
                new Color[]{new Color(154,184,190),new Color(89,125,139),
                    new Color(50,84,101),new Color(63,94,104),new Color(27,56,67)}));
        p.fill(casco);
        p.setStroke(new BasicStroke(.024f));p.setColor(new Color(211,243,238,172));p.draw(casco);
        p.setStroke(new BasicStroke(.012f));
        p.setColor(new Color(18,40,51,150));p.draw(new Line2D.Double(a+.19,y0+.075,b-.46,y0+.075));
        p.draw(new Line2D.Double(a+.19,y1-.075,b-.46,y1-.075));

        if(tipo==TipoEmbarcacao.PORTA_AVIOES){
            Path2D conves=new Path2D.Double();
            conves.moveTo(a+.25,y0+.055);conves.lineTo(b-.50,y0+.055);
            conves.lineTo(b-.18,.5);conves.lineTo(b-.50,y1-.055);
            conves.lineTo(a+.25,y1-.055);conves.quadTo(a+.11,.5,a+.25,y0+.055);conves.closePath();
            p.setColor(new Color(30,54,66));p.fill(conves);
            p.setColor(new Color(198,221,222,195));p.setStroke(new BasicStroke(.016f));p.draw(conves);
            p.setColor(new Color(224,232,209,158));p.setStroke(new BasicStroke(.018f));
            p.draw(new Line2D.Double(.39,.61,l-.53,.40));
            for(double x=.62;x<l-.58;x+=.35){
                p.setColor(new Color(239,239,220,180));
                p.fill(new RoundRectangle2D.Double(x,.493-(x/l)*.13,.17,.018,.01,.01));
            }
            p.setColor(new Color(228,244,226,110));
            p.draw(new Rectangle2D.Double(l*.36,.19,l*.24,.59));
            p.setColor(new Color(91,142,151));
            p.fill(new RoundRectangle2D.Double(l*.48,.12,.58,.135,.07,.07));
            p.setColor(CLARO);p.fill(new RoundRectangle2D.Double(l*.56,.14,.20,.08,.02,.02));
            for(double x=1.05;x<l-.42;x+=.95) caca(p,x,(x%2<1?.27:.72),.24);
            p.setColor(new Color(222,241,240,165));p.setFont(Tema.fonte(Font.BOLD,1));
        } else if(tipo==TipoEmbarcacao.SUBMARINO){
            p.setColor(new Color(13,37,50,170));
            p.fill(new Ellipse2D.Double(.25,.39,l-.36,.22));
            p.setColor(CABINE);
            p.fill(new RoundRectangle2D.Double(l*.39,.38,l*.24,.23,.16,.16));
            p.setColor(new Color(218,241,237));p.fill(new Rectangle2D.Double(l*.48,.29,.035,.13));
            p.setColor(new Color(234,241,231,150));p.draw(new Line2D.Double(.17,.50,l-.15,.5));
            p.setColor(new Color(19,42,51));p.fill(new Ellipse2D.Double(l-.24,.45,.10,.10));
        }else{
            p.setColor(new Color(26,53,64));
            p.fill(new RoundRectangle2D.Double(l*.32,.34,l*.34,.32,.09,.09));
            p.setColor(new Color(111,151,159));
            p.fill(new RoundRectangle2D.Double(l*.41,.285,l*.17,.43,.09,.09));
            p.setColor(new Color(183,213,213));
            p.fill(new RoundRectangle2D.Double(l*.47,.35,l*.07,.30,.035,.035));
            p.setColor(new Color(21,47,58));
            p.fill(new Rectangle2D.Double(l*.52,.38,l*.035,.25));
            p.setColor(new Color(222,242,233,145));
            p.setStroke(new BasicStroke(.018f));p.draw(new Line2D.Double(l*.49,.18,l*.49,.82));
            p.draw(new Line2D.Double(l*.45,.5,l*.57,.5));
            int qtd=tipo==TipoEmbarcacao.ENCOURACADO?4:tipo==TipoEmbarcacao.CRUZADOR?3:2;
            for(int i=0;i<qtd;i++){
                double x=i<qtd/2? .34+i*.36 : l-.80+(i-qtd/2)*.28;
                torre(p,x,.5,tipo==TipoEmbarcacao.ENCOURACADO?3:2);
            }
            if(l>=3){
                double x=.31;
                p.setColor(new Color(228,240,217,125));p.setStroke(new BasicStroke(.020f));
                p.draw(new Ellipse2D.Double(x,.30,.38,.40));
                p.draw(new Line2D.Double(x+.19,.34,x+.19,.66));
                p.draw(new Line2D.Double(x+.10,.5,x+.28,.5));
            }
            if(l>=2){
                p.setColor(new Color(15,42,53,180));
                for(int i=0;i<3;i++)p.fill(new RoundRectangle2D.Double(l*.66+i*.047,.23,.035,.095,.018,.018));
            }
        }
        p.setColor(new Color(250,102,96));p.fill(new Ellipse2D.Double(l-.51,y0+.065,.044,.044));
        p.setColor(new Color(73,240,198));p.fill(new Ellipse2D.Double(l-.51,y1-.11,.044,.044));
        p.setStroke(new BasicStroke(.010f));p.setColor(new Color(239,255,250,126));
        p.draw(new Line2D.Double(l-.51,.5,l-.33,.5));
        p.dispose();
    }

    private static void torre(Graphics2D p,double x,double y,int canhoes){
        p.setColor(new Color(21,45,57));
        p.fill(new Ellipse2D.Double(x-.12,y-.12,.24,.24));
        p.setColor(new Color(156,188,191));
        p.fill(new RoundRectangle2D.Double(x-.075,y-.077,.14,.154,.05,.05));
        p.setColor(new Color(233,235,216,170));
        p.setStroke(new BasicStroke(.025f));
        for(int k=0;k<canhoes;k++){
            double yy=y+(k-(canhoes-1)/2.0)*.036;
            p.draw(new Line2D.Double(x+.035,yy,x+.23,yy));
        }
    }

    private static void caca(Graphics2D p,double x,double y,double tam){
        Graphics2D q=(Graphics2D)p.create();q.translate(x,y);q.scale(tam,tam);
        Path2D av=new Path2D.Double();
        av.moveTo(-.55,-.12);av.lineTo(-.12,-.17);av.lineTo(.14,-.66);av.lineTo(.28,-.65);
        av.lineTo(.27,-.16);av.lineTo(.55,-.07);av.lineTo(.65,0);av.lineTo(.55,.07);
        av.lineTo(.27,.16);av.lineTo(.28,.65);av.lineTo(.14,.66);av.lineTo(-.12,.17);
        av.lineTo(-.55,.12);av.closePath();
        q.setColor(new Color(223,232,228,218));q.fill(av);
        q.setColor(new Color(27,65,75));q.fill(new Ellipse2D.Double(-.07,-.08,.25,.16));
        q.dispose();
    }
}
