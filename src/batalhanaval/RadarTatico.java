package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import javax.swing.*;

final class RadarTatico extends JComponent {
    private static final long serialVersionUID = 1L;
    private final int n;
    private final java.util.List<Eco> ecos = new ArrayList<>();
    private final Timer timer = new Timer(60, e -> { if (isShowing()) repaint(); });
    private long inicio = System.nanoTime();
    private static final class Eco {
        final int linha, coluna; final boolean acerto;
        Eco(int linha, int coluna, boolean acerto) { this.linha=linha; this.coluna=coluna; this.acerto=acerto; }
    }
    RadarTatico(int n) {
        this.n=n; setOpaque(false);
        setPreferredSize(new Dimension(268, 124));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));
        setAlignmentX(LEFT_ALIGNMENT);
    }
    void limpar(){ ecos.clear(); inicio=System.nanoTime(); repaint(); }
    void marcar(int l,int c,boolean acerto){ ecos.add(new Eco(l,c,acerto)); repaint(); }
    @Override public void addNotify(){ super.addNotify(); timer.start(); }
    @Override public void removeNotify(){ timer.stop(); super.removeNotify(); }
    private static void escrever(Graphics2D g,String texto,int x,int baseline,int largura){
        FontMetrics fm=g.getFontMetrics();
        while(!texto.isEmpty() && fm.stringWidth(texto)>largura) texto=texto.substring(0,texto.length()-1);
        g.drawString(texto,x,baseline);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D p=(Graphics2D)g.create(); Tema.suave(p);
        int w=getWidth(), h=getHeight(); if(w<80||h<50){p.dispose();return;}
        p.setClip(0,0,w,h);
        double r=Math.min(Math.min(51,h*.40),Math.max(31,w*.20));
        double cx=r+7,cy=h*.50;
        p.setPaint(new RadialGradientPaint(new Point2D.Double(cx,cy),(float)(r+4),
            new float[]{0,.72f,1f},new Color[]{new Color(5,42,56,220),new Color(9,52,70,135),new Color(5,26,40,0)}));
        p.fill(new Ellipse2D.Double(cx-r-4,cy-r-4,2*r+8,2*r+8));
        p.setColor(new Color(78,223,201,85)); p.setStroke(new BasicStroke(1f));
        for(int i=1;i<=4;i++){double d=i*r/4.;p.draw(new Ellipse2D.Double(cx-d,cy-d,2*d,2*d));}
        p.draw(new Line2D.Double(cx-r,cy,cx+r,cy));p.draw(new Line2D.Double(cx,cy-r,cx,cy+r));
        double a=(System.nanoTime()-inicio)/1e9*1.05;
        p.setColor(new Color(61,238,185,41));
        p.fill(new Arc2D.Double(cx-r,cy-r,2*r,2*r,-Math.toDegrees(a),41,Arc2D.PIE));
        p.setColor(new Color(103,252,209,210)); p.setStroke(new BasicStroke(1.7f));
        p.draw(new Line2D.Double(cx,cy,cx+Math.cos(a)*r,cy+Math.sin(a)*r));
        for(Eco eco:ecos){
            double px=cx-r*.76+(eco.coluna+.5)*r*1.52/n;
            double py=cy-r*.76+(eco.linha+.5)*r*1.52/n;
            p.setColor(eco.acerto?Tema.AMBAR:Tema.AZUL_CLARO);
            p.fill(new Ellipse2D.Double(px-3,py-3,6,6));
            if(eco.acerto)p.draw(new Ellipse2D.Double(px-6,py-6,12,12));
        }
        int x=(int)(cx+r+13), largura=Math.max(0,w-x-9);
        int topo=Math.max(11,(h-98)/2);
        p.setColor(new Color(77,199,242,23));
        p.fill(new RoundRectangle2D.Double(x-6,topo,Math.max(0,w-x+2),98,14,14));
        long hits=0;for(Eco e:ecos)if(e.acerto)hits++;
        String tituloSonar="SONAR ATIVO";
        p.setFont(Tema.fonte(Font.BOLD,11));
        p.setColor(Tema.DESTAQUE);
        FontMetrics tituloMetrics=p.getFontMetrics();
        p.drawString(tituloSonar,x+(largura-tituloMetrics.stringWidth(tituloSonar))/2,topo+16);

        int seloY=topo+23, seloH=17;
        String estado="VARREDURA ATIVA";
        p.setFont(Tema.fonte(Font.BOLD,10));
        int larguraSelo=Math.min(largura,p.getFontMetrics().stringWidth(estado)+26);
        int seloX=x+(largura-larguraSelo)/2;
        p.setColor(new Color(Tema.DESTAQUE.getRed(),Tema.DESTAQUE.getGreen(),Tema.DESTAQUE.getBlue(),24));
        p.fill(new RoundRectangle2D.Double(seloX,seloY,larguraSelo,seloH,9,9));
        p.setColor(new Color(Tema.DESTAQUE.getRed(),Tema.DESTAQUE.getGreen(),Tema.DESTAQUE.getBlue(),90));
        p.draw(new RoundRectangle2D.Double(seloX+.5,seloY+.5,Math.max(0,larguraSelo-1),seloH-1,9,9));
        p.setColor(Tema.DESTAQUE);
        p.fill(new Ellipse2D.Double(seloX+7,seloY+6,5,5));
        p.setColor(Tema.AZUL_CLARO);
        escrever(p,estado,seloX+17,seloY+12,Math.max(0,larguraSelo-20));

        int divisorY=topo+47;
        p.setColor(new Color(126,185,220,48));
        p.drawLine(x,divisorY,x+largura,divisorY);
        int coluna=largura/2;
        p.setColor(new Color(126,185,220,34));
        p.drawLine(x+coluna,divisorY+5,x+coluna,topo+91);
        desenharMetrica(p,x,coluna,topo+61,topo+82,"ACERTOS",hits,Tema.VERDE);
        desenharMetrica(p,x+coluna,largura-coluna,topo+61,topo+82,"DISPAROS",ecos.size(),Tema.VERMELHO);
        p.dispose();
    }

    private void desenharMetrica(Graphics2D p,int x,int largura,int linhaRotulo,int linhaValor,
                                  String rotulo,long valor,Color cor) {
        p.setFont(Tema.fonte(Font.BOLD,9));
        p.setColor(Tema.TEXTO_SUAVE);
        FontMetrics rotuloMetrics=p.getFontMetrics();
        p.drawString(rotulo,x+(largura-rotuloMetrics.stringWidth(rotulo))/2,linhaRotulo);
        p.setFont(Tema.fonte(Font.BOLD,16));
        p.setColor(cor);
        String texto=String.valueOf(valor);
        FontMetrics valorMetrics=p.getFontMetrics();
        p.drawString(texto,x+(largura-valorMetrics.stringWidth(texto))/2,linhaValor);
    }
}
