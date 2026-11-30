package batalhanaval;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.JButton;

final class BotaoNivel extends JButton {
    private static final long serialVersionUID = 1L;
    private final String nome, detalhe;
    private final int dificuldade;
    private boolean hover;
    private float iluminacao;
    private final javax.swing.Timer transicao = new javax.swing.Timer(17,e -> {
        float alvo=hover?1f:0f;
        iluminacao += (alvo-iluminacao)*.23f;
        if(Math.abs(alvo-iluminacao)<.015f) { iluminacao=alvo; ((javax.swing.Timer)e.getSource()).stop(); }
        repaint();
    });
    BotaoNivel(String nome, String detalhe, int dificuldade) {
        this.nome=nome;this.detalhe=detalhe;this.dificuldade=dificuldade;
        setFocusable(false);setContentAreaFilled(false);setBorderPainted(false);setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(350,58));setMaximumSize(new Dimension(Integer.MAX_VALUE,58));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e){hover=true;transicao.start();}
            @Override public void mouseExited(MouseEvent e){hover=false;transicao.start();}
        });
    }
    private static Color misturar(Color a,Color b,float t){
        return new Color((int)(a.getRed()*(1-t)+b.getRed()*t), (int)(a.getGreen()*(1-t)+b.getGreen()*t),
                (int)(a.getBlue()*(1-t)+b.getBlue()*t), (int)(a.getAlpha()*(1-t)+b.getAlpha()*t));
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D p=(Graphics2D)g.create(); Tema.suave(p);
        int w=getWidth(),h=getHeight();
        Shape s=new RoundRectangle2D.Double(.7,.7,w-1.4,h-1.4,14,14);
        Color hoverFundo = misturar(new Color(0x0B2238),new Color(0x123B57),iluminacao);
        p.setPaint(new GradientPaint(0,0,hoverFundo,w,h,new Color(0x091B2D)));
        p.fill(s);
        p.setColor(misturar(new Color(66,124,172,95),Tema.AZUL_CLARO,iluminacao));
        p.setStroke(new BasicStroke(1.05f)); p.draw(s);
        p.setColor(new Color(110,205,255,(int)(26+28*iluminacao)));
        p.fill(new RoundRectangle2D.Double(1,2,6,h-4,5,5));
        p.setColor(new Color(110,205,255,18));
        p.fill(new RoundRectangle2D.Double(1,1,w-2,18,12,12));

        p.setColor(misturar(new Color(0x2A5677),Tema.AZUL_CLARO,iluminacao));
        p.fill(new RoundRectangle2D.Double(13,9,39,39,10,10));
        p.setFont(Tema.fonte(Font.BOLD,16)); p.setColor(hover?new Color(0x051723):Tema.TEXTO);
        String n="0"+dificuldade;
        p.drawString(n,33-p.getFontMetrics().stringWidth(n)/2,34);

        p.setFont(Tema.fonte(Font.BOLD,16));p.setColor(Tema.TEXTO);p.drawString(nome,68,24);
        p.setFont(Tema.fonte(Font.PLAIN,12));p.setColor(Tema.TEXTO_SUAVE);p.drawString(detalhe,68,42);

        int dx=w-82;
        for(int i=0;i<3;i++) {
            p.setColor(i<dificuldade?(hover?Tema.AZUL_CLARO:Tema.AMBAR):new Color(0x35546A));
            p.fillRoundRect(dx+i*12,26,8,8,3,3);
        }
        p.setColor(hover?Tema.AZUL_CLARO:Tema.TEXTO_SUAVE);
        p.setStroke(new BasicStroke(1.8f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        int x=w-24,y=28;p.drawLine(x-7,y,x+1,y);p.drawLine(x-2,y-4,x+2,y);p.drawLine(x+2,y,x-2,y+4);
        p.dispose();
    }
}
