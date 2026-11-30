package batalhanaval;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.function.BooleanSupplier;
import javax.swing.*;

final class CasaBotao extends JButton {
    private static final long serialVersionUID = 1L;
    private boolean livre=true,mouseSobre;
    private int marcadorResultado; 
    private String coordenada="";
    private int colunaMapa,linhaMapa;
    private long inicioAfundamento;
    private final Timer fumaça=new Timer(55,e->{if(System.nanoTime()-inicioAfundamento>1_650_000_000L)((Timer)e.getSource()).stop();repaint();});
    private BooleanSupplier podeJogar=()->true;
    private final Timer hoverTimer=new Timer(45,e->repaint());
    CasaBotao(int casa){
        setPreferredSize(new Dimension(casa,casa));
        setMargin(new Insets(0,0,0,0));setFocusPainted(false);setFocusable(false);
        setContentAreaFilled(false);setBorderPainted(false);setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder());
        addMouseListener(new MouseAdapter(){
            @Override public void mouseEntered(MouseEvent e){mouseSobre=true;hoverTimer.start();atualizar();}
            @Override public void mouseExited(MouseEvent e){mouseSobre=false;hoverTimer.stop();atualizar();}
        });
    }
    @Override public void removeNotify(){hoverTimer.stop();fumaça.stop();super.removeNotify();}
    void setCoordenada(String c){coordenada=c; if(c.length()>1){colunaMapa=c.charAt(0)-'A';try{linhaMapa=Integer.parseInt(c.substring(1))-1;}catch(NumberFormatException ex){linhaMapa=0;}}}
    void setLivre(boolean livre){this.livre=livre;if(livre){fumaça.stop();marcadorResultado=0;}atualizar();}
    void marcarResultado(int tipo){marcadorResultado=tipo;repaint();}
    void destacarAfundamento(){inicioAfundamento=System.nanoTime();fumaça.restart();repaint();}
    void setCondicao(BooleanSupplier condicao){podeJogar=condicao;}
    void atualizar(){setCursor(Cursor.getPredefinedCursor(ativa()?Cursor.HAND_CURSOR:Cursor.DEFAULT_CURSOR));repaint();}
    private boolean ativa(){return livre&&podeJogar.getAsBoolean();}
    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g);
        if (livre && !mouseSobre && getIcon()!=null) {
            Graphics2D mar=(Graphics2D)g.create(); Tema.suave(mar);
            int w=getWidth(),h=getHeight();
            double t=System.nanoTime()/1e9;
            double fase=t*.70+linhaMapa*.34+colunaMapa*.24;
            double yy=h*(.36 + .19*Math.sin(fase));
            mar.setStroke(new BasicStroke(1.1f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            int brilho=(int)(18+14*(1+Math.sin(fase))*.5);
            mar.setColor(new Color(126,226,248,brilho));
            java.awt.geom.Path2D onda=new java.awt.geom.Path2D.Double();
            onda.moveTo(6,yy);
            for(int x=6;x<w-3;x+=4) onda.lineTo(x,yy+Math.sin(x*.20+fase)*1.8);
            mar.draw(onda);
            double luz=(Math.sin(t*.47+(colunaMapa*w+w*.5)/155. + linhaMapa*.25)+1)*.5;
            mar.setColor(new Color(100,216,255,(int)(luz*18)));
            mar.fill(new Rectangle2D.Double(2,2,w-4,h-4));
            mar.setPaint(new GradientPaint(0,(float)Math.max(0,yy-10),new Color(74,188,243,0),
                    0,(float)Math.min(h,yy+12),new Color(74,188,243,10)));
            mar.fill(new Rectangle2D.Double(3,Math.max(3,yy-10),w-6,20));
            mar.dispose();
        }
        if(marcadorResultado != 0){
            Graphics2D marca=(Graphics2D)g.create();Tema.suave(marca);
            int w=getWidth(),h=getHeight();
            Color c=marcadorResultado==1?Tema.AZUL_CLARO:
                    marcadorResultado==2?Tema.AMBAR:
                    marcadorResultado==3?Tema.VERMELHO:Tema.DESTAQUE;
            marca.setStroke(new BasicStroke(1.15f));
            marca.setColor(Tema.translucido(c,marcadorResultado==1?95:160));
            marca.draw(new RoundRectangle2D.Double(2.5,2.5,w-5,h-5,7,7));
            marca.setColor(Tema.translucido(c,210));
            marca.fill(new Ellipse2D.Double(w-12,h-12,5.2,5.2));
            marca.dispose();
        }
        if(fumaça.isRunning()) {
            double progresso=Math.min(1,(System.nanoTime()-inicioAfundamento)/1_650_000_000.0);
            Graphics2D q=(Graphics2D)g.create();Tema.suave(q);
            int w=getWidth(),h=getHeight();
            q.setColor(new Color(6,19,28,(int)(70*(1-progresso))));
            q.fill(new RoundRectangle2D.Double(2,2,w-4,h-4,8,8));
            for(int i=0;i<4;i++) {
                double x=w*.35+Math.sin(progresso*7+i*2.4)*w*.12;
                double y=h*.48-progresso*h*.5-i*4;
                double d=7+12*progresso+i*1.8;
                q.setColor(new Color(39,56,64,(int)(112*(1-progresso))));
                q.fill(new Ellipse2D.Double(x-d/2,y-d/2,d,d));
            }
            q.dispose();
        }
        if(isFocusOwner()&&!mouseSobre&&ativa()) {
            Graphics2D foco=(Graphics2D)g.create();Tema.suave(foco);
            foco.setColor(new Color(127,228,255,180));
            foco.setStroke(new BasicStroke(1.3f));
            foco.draw(new RoundRectangle2D.Double(2,2,getWidth()-4,getHeight()-4,7,7));
            foco.dispose();
        }
        if(mouseSobre&&ativa()){
            Graphics2D p=(Graphics2D)g.create();Tema.suave(p);
            int w=getWidth(),h=getHeight();
            double pulso=(Math.sin(System.nanoTime()/1e9*5)+1)/2;
            p.setColor(new Color(91,181,255,(int)(19+pulso*33)));
            p.fill(new RoundRectangle2D.Double(1,1,w-2,h-2,8,8));
            p.setColor(new Color(102,190,255,(int)(165+pulso*75)));
            p.setStroke(new BasicStroke(1.7f));
            int z=Math.max(6,w/6);
            p.drawLine(2,2,2,2+z);p.drawLine(2,2,2+z,2);
            p.drawLine(w-3,2,w-3-z,2);p.drawLine(w-3,2,w-3,2+z);
            p.drawLine(2,h-3,2+z,h-3);p.drawLine(2,h-3,2,h-3-z);
            p.drawLine(w-3,h-3,w-3-z,h-3);p.drawLine(w-3,h-3,w-3,h-3-z);
            p.setStroke(new BasicStroke(1f));p.setColor(new Color(138,213,255,178));
            p.drawLine(w/2-6,h/2,w/2+6,h/2);p.drawLine(w/2,h/2-6,w/2,h/2+6);
            p.setFont(Tema.fonte(Font.BOLD,Math.max(9,w/6)));
            p.setColor(new Color(225,255,250,210));
            p.drawString(coordenada,4,h-6);
            p.dispose();
        }
    }
}
