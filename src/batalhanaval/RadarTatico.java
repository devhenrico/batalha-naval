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
        final int alturaPainel=98, passo=19;
        Font titulo=Tema.fonte(Font.BOLD,11);
        Font corpo=Tema.fonte(Font.PLAIN,12);
        FontMetrics fm=p.getFontMetrics(corpo);
        int alturaGrupo=fm.getHeight()+passo*3;
        int primeiro=topo+(alturaPainel-alturaGrupo)/2+fm.getAscent();
        p.setFont(titulo);p.setColor(Tema.DESTAQUE);
        escrever(p,"SONAR ATIVO",x,primeiro,largura);
        p.setFont(corpo);p.setColor(new Color(132,184,222));
        escrever(p,"Varredura em curso",x,primeiro+passo,largura);
        p.setColor(Tema.TEXTO_SUAVE);
        long hits=0;for(Eco e:ecos)if(e.acerto)hits++;
        escrever(p,"Acertos: "+hits,x,primeiro+2*passo,largura);
        escrever(p,"Disparos: "+ecos.size(),x,primeiro+3*passo,largura);
        p.dispose();
    }
}
