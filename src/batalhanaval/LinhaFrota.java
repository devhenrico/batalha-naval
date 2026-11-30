package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.JComponent;

final class LinhaFrota extends JComponent {
    private static final long serialVersionUID = 1L;
    private final String nome;
    private final TipoEmbarcacao tipo;
    private final int quantidade;
    private int afundadas;

    LinhaFrota(String nome,int tamanho,int quantidade){
        this.nome=nome;
        this.tipo=TipoEmbarcacao.values()[Math.max(0, Math.min(4,tamanho-1))];
        this.quantidade=quantidade;
        setOpaque(false);setAlignmentX(LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(272,28));
        setMaximumSize(new Dimension(Integer.MAX_VALUE,28));
    }
    void setAfundadas(int v){afundadas=v;repaint();}
    @Override protected void paintComponent(Graphics g){
        Graphics2D p=(Graphics2D)g.create();Tema.suave(p);
        int w=getWidth();
        boolean completa=afundadas>=quantidade;
        p.setFont(Tema.fonte(Font.PLAIN,13));
        p.setColor(completa?Tema.TEXTO_SUAVE:Tema.TEXTO);
        p.drawString(nome,0,19);
        Graphics2D arte=(Graphics2D)p.create();
        double largura=tipo.getTamanho()*15.0;
        double escala=Math.min(1.0,70.0/largura);
        arte.translate(106+(70-largura*escala)/2,6);
        arte.scale(escala,escala);
        ArteFrota.desenharNavio(arte,tipo,15);
        arte.dispose();
        int gap=quantidade>4?9:11;
        for(int i=0;i<quantidade;i++){
            int x=190+i*gap;
            p.setColor(i<afundadas?Tema.VERMELHO:new Color(70,111,124));
            p.fill(new RoundRectangle2D.Double(x,11,7,7,3,3));
        }
        p.setFont(Tema.fonte(Font.BOLD,12));
        p.setColor(completa?Tema.VERDE:Tema.TEXTO_SUAVE);
        String contador=afundadas+"/"+quantidade;
        int f=p.getFontMetrics().stringWidth(contador);
        p.drawString(contador,w-f,19);
        p.dispose();
    }
}
