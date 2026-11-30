package batalhanaval;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;

public final class Icones {
    private static final Color MAR = new Color(0x0B344F);            
    private static final Color MAR_REVELADO = new Color(0x0A213B);   
    private static final Color ANEL = new Color(0x86C7F7);
    private static final Color CASCO = new Color(0xA3C5CC);
    private static final Color CASCO_ESCURO = new Color(0x74869F);

    private Icones() { }

    private static final double ESCALA = escalaDaTela();

    private static double escalaDaTela() {
        try {
            if (GraphicsEnvironment.isHeadless()) return 1.0;
            double s = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                    .getDefaultConfiguration().getDefaultTransform().getScaleX();
            return Math.max(1.0, s);
        } catch (Exception | Error e) {
            return 1.0;
        }
    }

    private static BufferedImage nova(int t) {
        int p = (int) Math.round(t * ESCALA);
        return new BufferedImage(p, p, BufferedImage.TYPE_INT_ARGB);
    }

    private static Graphics2D pincel(BufferedImage img, int t) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double f = img.getWidth() / (double) t;
        g.scale(f, f);
        return g;
    }

    private static void ladrilho(Graphics2D g, int t, Color cor) {
        RoundRectangle2D forma = new RoundRectangle2D.Double(.65,.65,t-1.3,t-1.3,Math.max(5,t*.11),Math.max(5,t*.11));
        g.setPaint(new java.awt.GradientPaint(0,0,new Color(
                Math.min(255,cor.getRed()+19),Math.min(255,cor.getGreen()+26),Math.min(255,cor.getBlue()+34)),
                t,t,new Color(Math.max(0,cor.getRed()-2),Math.max(0,cor.getGreen()-5),Math.max(0,cor.getBlue()-3))));
        g.fill(forma);
        g.setClip(forma);
        g.setPaint(new java.awt.RadialGradientPaint(new java.awt.geom.Point2D.Double(t*.26,t*.11),
                Math.max(2,(float)(t*.88)),new float[]{0f,.5f,1f},
                new Color[]{new Color(105,213,246,36),new Color(38,119,180,15),new Color(0,0,0,0)}));
        g.fillRect(0,0,t,t);
        g.setColor(new Color(130,205,252,32));
        g.setStroke(new BasicStroke(.85f));
        for(int n=0;n<3;n++) {
            java.awt.geom.Path2D line=new java.awt.geom.Path2D.Double();
            double y=t*(.30+n*.22); line.moveTo(0,y);
            for(int x=0;x<=t+5;x+=5) line.lineTo(x,y+Math.sin(x*.115+n*.95)*t*.032);
            g.draw(line);
        }
        g.setColor(new Color(170,226,248,25));
        g.draw(new Line2D.Double(t*.5,t*.12,t*.5,t*.88));
        g.draw(new Line2D.Double(t*.12,t*.5,t*.88,t*.5));
        g.setColor(new Color(156,225,255,95));
        g.draw(new Line2D.Double(t*.11,t*.11,t*.30,t*.11));
        g.draw(new Line2D.Double(t*.11,t*.11,t*.11,t*.30));
        g.setClip(null);
        g.setColor(new Color(92,178,221,70)); g.setStroke(new BasicStroke(1f)); g.draw(forma);
    }

    private static float traco(int t, double fracao) {
        return (float) Math.max(1.4, t * fracao);
    }


    public static ImageIcon desconhecido(int t) {
        BufferedImage img = nova(t);
        Graphics2D g = pincel(img, t);
        ladrilho(g, t, MAR);
        g.dispose();
        return new IconeNitido(img, t);
    }

    public static ImageIcon dica(int t) {
        BufferedImage img = nova(t);
        Graphics2D g = pincel(img, t);
        ladrilho(g, t, MAR);
        double c = t / 2.0;
        g.setColor(Tema.DESTAQUE);
        g.setStroke(new BasicStroke(traco(t, 0.06)));
        double d = t * 0.52;
        g.draw(new Ellipse2D.Double(c - d / 2, c - d / 2, d, d));
        double p = t * 0.06;
        g.fill(new Ellipse2D.Double(c - p, c - p, p * 2, p * 2));
        g.dispose();
        return new IconeNitido(img, t);
    }

    public static ImageIcon agua(int t) {
        BufferedImage img = nova(t);
        Graphics2D g = pincel(img, t);
        ladrilho(g, t, MAR_REVELADO);
        aneis(g, t, ANEL, 255, 0.11, 0.23);
        g.dispose();
        return new IconeNitido(img, t);
    }

    public static ImageIcon respingo(int t, int fase) {
        BufferedImage img = nova(t);
        Graphics2D g = pincel(img, t);
        ladrilho(g, t, MAR);
        if (fase == 1) {
            aneis(g, t, new Color(0xBBD0EC), 255, 0.09);
            double c = t / 2.0;
            double p = t * 0.03;
            g.setColor(new Color(0xBBD0EC));
            double[][] gotas = {{-0.19, -0.22}, {0.19, -0.22}, {-0.27, -0.06}, {0.27, -0.06}};
            for (double[] go : gotas) g.fill(new Ellipse2D.Double(c + go[0] * t - p, c + go[1] * t - p, p * 2, p * 2));
        } else {
            aneis(g, t, new Color(0xBBD0EC), 255, 0.09, 0.21);
        }
        g.dispose();
        return new IconeNitido(img, t);
    }

    private static void aneis(Graphics2D g, int t, Color cor, int alfa, double... raios) {
        double c = t / 2.0;
        g.setStroke(new BasicStroke(traco(t, 0.035)));
        for (int i = 0; i < raios.length; i++) {
            int a = (i == raios.length - 1 && raios.length > 1) ? alfa / 2 : alfa;
            g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), a));
            double d = raios[i] * t * 2;
            g.draw(new Ellipse2D.Double(c - d / 2, c - d / 2, d, d));
        }
    }

    public static ImageIcon explosao(int t, int fase) {
        BufferedImage img = nova(t);
        Graphics2D g = pincel(img, t);
        ladrilho(g,t,MAR);
        double cx=t*.5,cy=t*.5;
        double k=new double[]{0,.26,.63,1}[Math.min(3,Math.max(1,fase))];
        double r=t*(.13+.39*k);
        g.setPaint(new java.awt.RadialGradientPaint(new java.awt.geom.Point2D.Double(cx,cy),(float)r,
                new float[]{0,.23f,.62f,1},new Color[]{new Color(255,255,233),
                        new Color(255,212,125),new Color(255,92,57,210),new Color(255,60,45,0)}));
        g.fill(new Ellipse2D.Double(cx-r,cy-r,r*2,r*2));
        g.setStroke(new BasicStroke(Math.max(1.4f,t*.025f),BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        for(int i=0;i<13;i++){
            double a=i*Math.PI*2/13.0+fase*.19;
            double r1=r*.6,r2=r*(1.04+(i%3)*.16);
            g.setColor(i%3==0?new Color(255,238,189,240):new Color(255,132,82,210));
            g.draw(new Line2D.Double(cx+Math.cos(a)*r1,cy+Math.sin(a)*r1,
                    cx+Math.cos(a)*r2,cy+Math.sin(a)*r2));
        }
        g.setColor(new Color(255,251,229,210));
        double d=t*.035;
        g.fill(new Ellipse2D.Double(cx-d,cy-d,2*d,2*d));
        g.dispose();
        return new IconeNitido(img,t);
    }

    public static ImageIcon acerto(int t) {
        return ArteFrota.icone(t,TipoEmbarcacao.SUBMARINO,false,0,1);
    }

    public static ImageIcon afundado(int t) {
        return ArteFrota.icone(t,TipoEmbarcacao.SUBMARINO,false,0,2);
    }

    public static ImageIcon navio(int t) {
        BufferedImage img = nova(t);
        Graphics2D g = pincel(img, t);
        ladrilho(g, t, MAR);
        silhueta(g, t * 0.10, t * 0.22, t * 0.80, t * 0.56, CASCO_ESCURO, CASCO);
        g.dispose();
        return new IconeNitido(img, t);
    }

    public static ImageIcon casco(int t, boolean popa, boolean proa) {
        BufferedImage img = nova(t);
        Graphics2D g = pincel(img, t);
        ladrilho(g, t, MAR);
        double y0 = t * 0.28;
        double y1 = t * 0.72;
        double r = t * 0.20;
        double xi = popa ? t * 0.06 : 0;
        double xf = proa ? t * 0.96 : t;
        double inicio = popa ? xi + r : 0;

        Path2D forma = new Path2D.Double();
        forma.moveTo(inicio, y0);
        if (proa) {
            forma.lineTo(t * 0.58, y0);
            forma.lineTo(xf, t * 0.5);
            forma.lineTo(t * 0.58, y1);
        } else {
            forma.lineTo(xf, y0);
            forma.lineTo(xf, y1);
        }
        forma.lineTo(inicio, y1);
        if (popa) {
            forma.quadTo(xi, y1, xi, y1 - r);
            forma.lineTo(xi, y0 + r);
            forma.quadTo(xi, y0, xi + r, y0);
        }
        forma.closePath();
        g.setColor(CASCO);
        g.fill(forma);
        g.dispose();
        return new IconeNitido(img, t);
    }


    public static ImageIcon logo(int t, Color cor) {
        BufferedImage img = nova(t);
        Graphics2D g = pincel(img, t);
        silhueta(g, t * 0.02, t * 0.18, t * 0.96, t * 0.64, cor, cor);
        g.dispose();
        return new IconeNitido(img, t);
    }

    public static ImageIcon selo(int t, boolean venceu) {
        BufferedImage img = nova(t);
        Graphics2D g = pincel(img, t);
        Color cor = venceu ? Tema.VERDE : Tema.VERMELHO;
        double m = t * 0.04;
        g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 36));
        g.fill(new Ellipse2D.Double(m, m, t - 2 * m, t - 2 * m));
        g.setColor(cor);
        g.setStroke(new BasicStroke(traco(t, 0.04)));
        g.draw(new Ellipse2D.Double(m, m, t - 2 * m, t - 2 * m));
        g.setStroke(new BasicStroke(traco(t, 0.075), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D simbolo = new Path2D.Double();
        if (venceu) {
            simbolo.moveTo(t * 0.29, t * 0.52);
            simbolo.lineTo(t * 0.44, t * 0.66);
            simbolo.lineTo(t * 0.72, t * 0.34);
            g.draw(simbolo);
        } else {
            g.draw(new Line2D.Double(t * 0.33, t * 0.33, t * 0.67, t * 0.67));
            g.draw(new Line2D.Double(t * 0.67, t * 0.33, t * 0.33, t * 0.67));
        }
        g.dispose();
        return new IconeNitido(img, t);
    }

    private static List<Image> imagensJanela;

    public static synchronized List<Image> imagensDaJanela() {
        if (imagensJanela == null) {
            imagensJanela = new ArrayList<>();
            for (int t : new int[]{16, 24, 32, 48, 64, 128}) imagensJanela.add(iconeDaJanela(t));
        }
        return imagensJanela;
    }

    private static BufferedImage iconeDaJanela(int t) {
        BufferedImage img = new BufferedImage(t, t, BufferedImage.TYPE_INT_ARGB);   
        Graphics2D g = pincel(img, t);
        g.setColor(Tema.DESTAQUE);
        g.fill(new RoundRectangle2D.Double(0, 0, t, t, t * 0.24, t * 0.24));
        silhueta(g, t * 0.14, t * 0.26, t * 0.72, t * 0.50, Color.WHITE, new Color(255, 255, 255, 200));
        g.dispose();
        return img;
    }


    private static void silhueta(Graphics2D g, double x, double y, double w, double h, Color casco, Color cabine) {
        Path2D forma = new Path2D.Double();
        forma.moveTo(x, y + h * 0.58);
        forma.lineTo(x + w, y + h * 0.58);
        forma.lineTo(x + w * 0.86, y + h);
        forma.lineTo(x + w * 0.14, y + h);
        forma.closePath();
        g.setColor(casco);
        g.fill(forma);
        g.setColor(cabine);
        g.fill(new RoundRectangle2D.Double(x + w * 0.22, y + h * 0.28, w * 0.44, h * 0.28, h * 0.08, h * 0.08));
        g.fill(new RoundRectangle2D.Double(x + w * 0.33, y + h * 0.08, w * 0.22, h * 0.2, h * 0.06, h * 0.06));
        g.setColor(casco);
        g.fill(new Rectangle2D.Double(x + w * 0.70, y + h * 0.26, w * 0.09, h * 0.30));
    }

}
