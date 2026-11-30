package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.JComponent;

final class PainelResumoMissao extends JComponent {
    private static final long serialVersionUID = 1L;
    private final boolean duelo;
    PainelResumoMissao(boolean duelo){
        this.duelo=duelo;setOpaque(false);setAlignmentX(LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(330,60));setMaximumSize(new Dimension(Integer.MAX_VALUE,60));
    }
    @Override protected void paintComponent(Graphics g){
        Graphics2D p=(Graphics2D)g.create();Tema.suave(p);int w=getWidth();
        Color acento=duelo?Tema.DESTAQUE:Tema.AZUL_CLARO;
        p.setColor(new Color(120,177,234,72));p.drawLine(0,4,w,4);
        p.setFont(Tema.fonte(Font.BOLD,10));p.setColor(acento);
        p.drawString(duelo?"DUELO / DEFESA DA FROTA":"OPERAÇÃO / CAÇA AO ALVO",2,20);
        TipoEmbarcacao[] tipos={TipoEmbarcacao.SUBMARINO,TipoEmbarcacao.DESTROIER,TipoEmbarcacao.CRUZADOR};
        int largura=62, espaco=6, grupo=largura*3+espaco*2;
        int posicao=Math.max(0,w-grupo-3),topo=14,altura=31;
        for(int i=0;i<tipos.length;i++){
            int x=posicao+i*(largura+espaco);
            Shape bloco=new RoundRectangle2D.Double(x+.5,topo+.5,largura-1,altura-1,9,9);
            p.setColor(new Color(37,83,111,55));p.fill(bloco);
            p.setColor(new Color(105,166,207,67));p.draw(bloco);
            int unidade=15;int comprimento=tipos[i].getTamanho()*unidade;
            Graphics2D n=(Graphics2D)p.create();n.translate(x+(largura-comprimento)/2.,topo+(altura-unidade)/2.);
            ArteFrota.desenharNavio(n,tipos[i],unidade);n.dispose();
        }
        p.setFont(Tema.fonte(Font.PLAIN,11));p.setColor(Tema.TEXTO_SUAVE);
        String descricao=duelo?"Turnos alternados • Inimigo Tático":"Munição limitada • Precisão Decisiva";
        int espacoTexto=posicao-14;
        if (p.getFontMetrics().stringWidth(descricao) > espacoTexto)
            descricao=duelo?"Turnos alternados • IA tática":"Tiros limitados • precisão";
        if (p.getFontMetrics().stringWidth(descricao) > espacoTexto)
            descricao=duelo?"Turnos alternados":"Tiros limitados";
        p.drawString(descricao,2,37);
        p.dispose();
    }
}
