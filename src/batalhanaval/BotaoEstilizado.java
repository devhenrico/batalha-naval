package batalhanaval;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.JButton;
import javax.swing.SwingConstants;

public class BotaoEstilizado extends JButton {
    private static final long serialVersionUID = 1L;
    private final Color cor;
    private boolean hover;
    private boolean contorno;
    private boolean estadoSom;
    private boolean somLigado;
    public BotaoEstilizado(String texto, Color cor) {
        super(texto);
        this.cor = cor;
        setFont(Tema.fonte(Font.BOLD,13));
        setForeground(new Color(0xF6FFFD));
        setMargin(new Insets(4,12,4,12));
        setFocusable(false); setContentAreaFilled(false); setBorderPainted(false); setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {hover=true; if(contorno)setForeground(Tema.TEXTO); repaint();}
            @Override public void mouseExited(MouseEvent e) {hover=false; if(contorno)setForeground(Tema.TEXTO); repaint();}
        });
    }
    public static BotaoEstilizado contorno(String texto) {
        String chave=texto.toLowerCase(java.util.Locale.ROOT);
        Color fundo=chave.startsWith("dica") ? new Color(0x126B70)
                : chave.startsWith("ajuda") || chave.contains("manual") ? new Color(0x1D4E89)
                : chave.equals("menu") ? new Color(0x3A4564)
                : new Color(0x244563);
        BotaoEstilizado b=new BotaoEstilizado(texto,fundo);
        b.contorno=true;
        b.setForeground(Tema.TEXTO);
        return b;
    }
    void marcarSom(boolean ligado) {
        estadoSom=true; somLigado=ligado; setForeground(ligado?Tema.DESTAQUE:Tema.TEXTO_SUAVE); repaint();
    }
    private static Color mix(Color c, Color d, float q) {
        return new Color((int)(c.getRed()*(1-q)+d.getRed()*q), (int)(c.getGreen()*(1-q)+d.getGreen()*q),
                (int)(c.getBlue()*(1-q)+d.getBlue()*q));
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D p=(Graphics2D)g.create(); Tema.suave(p);
        int w=getWidth(),h=getHeight();
        String texto=getText()==null?"":getText();
        p.setFont(getFont());
        FontMetrics metrica=p.getFontMetrics();
        Shape s = new RoundRectangle2D.Double(.8,.8,w-1.6,h-1.6,12,12);
        boolean down=getModel().isPressed();
        Color glow = Tema.DESTAQUE;
        for (int i=4;i>=1;i--) {
            int alpha = hover ? 5 + i*4 : 2 + i*2;
            p.setColor(new Color(glow.getRed(),glow.getGreen(),glow.getBlue(),alpha));
            p.fill(new RoundRectangle2D.Double(-i*.55,-i*.55,w-1+i*1.1,h-1+i*1.1,14+i*2,14+i*2));
        }
        if(estadoSom) {
            Color ativo=somLigado?Tema.DESTAQUE:Tema.AMBAR;
            p.setPaint(new GradientPaint(0,0,new Color(ativo.getRed(),ativo.getGreen(),ativo.getBlue(),hover?44:26), w,h,new Color(10,29,46,160)));
            p.fill(s);
            p.setColor(new Color(ativo.getRed(),ativo.getGreen(),ativo.getBlue(),hover?120:90));
            if(!hover){ p.setStroke(new BasicStroke(1f)); p.draw(s); }
            int inicio=(w-(7+9+metrica.stringWidth(texto)))/2;
            p.setColor(ativo);
            p.fill(new Ellipse2D.Double(inicio,h/2-3.5,7,7));
        } else if(contorno) {
            Color base=down?mix(cor,Color.BLACK,.19f):hover?mix(cor,Color.WHITE,.18f):cor;
            p.setPaint(new GradientPaint(0,0,mix(base,Color.WHITE,.08f),w,h,mix(base,Color.BLACK,.14f)));
            p.fill(s);
            p.setColor(new Color(Tema.DESTAQUE.getRed(),Tema.DESTAQUE.getGreen(),Tema.DESTAQUE.getBlue(),hover?34:22));
            p.fill(new RoundRectangle2D.Double(1.8,1.8,w-3.6,h-3.6,12,12));
            if(!hover){
                p.setColor(new Color(106,177,220,108));
                p.setStroke(new BasicStroke(1f));p.draw(s);
            }
            if(!hover){ p.setColor(new Color(232,251,255,28)); p.drawLine(12,2,Math.max(12,w-12),2); }
        } else {
            Color base=down?mix(cor,Color.BLACK,.22f):hover?mix(cor,Color.WHITE,.13f):cor;
            p.setPaint(new GradientPaint(0,0,mix(base,Color.WHITE,.13f),w,h,mix(base,Color.BLACK,.17f)));
            p.fill(s);
            p.setColor(new Color(Tema.DESTAQUE.getRed(),Tema.DESTAQUE.getGreen(),Tema.DESTAQUE.getBlue(),hover?42:26));
            p.fill(new RoundRectangle2D.Double(1.2,1.2,w-2.4,h-2.4,12,12));
            if(!hover) {p.setColor(new Color(197,255,253,52));p.draw(s);}
        }
        if (!texto.isEmpty()) {
            int larguraTexto=metrica.stringWidth(texto);
            Insets margem=getMargin();
            int x;
            if (estadoSom) x=(w-(7+9+larguraTexto))/2+16;
            else if (getHorizontalAlignment()==SwingConstants.LEFT) x=margem.left;
            else if (getHorizontalAlignment()==SwingConstants.RIGHT) x=w-margem.right-larguraTexto;
            else x=(w-larguraTexto)/2;
            p.setColor(isEnabled()?getForeground():new Color(0xD5E8F4));
            p.drawString(texto,x,(h-metrica.getHeight())/2+metrica.getAscent());
        }
        p.dispose();
    }
}
