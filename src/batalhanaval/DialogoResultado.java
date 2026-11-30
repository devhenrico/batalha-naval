package batalhanaval;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class DialogoResultado extends JDialog {
    private static final long serialVersionUID = 1L;
    public static final int JOGAR_NOVAMENTE = 0;
    public static final int TROCAR_NIVEL = 1;
    public static final int SAIR = 2;

    private Timer animacaoClasse;
    private int escolha = -1; 

    private DialogoResultado(JFrame dono, boolean venceu, String titulo, String[] mensagens,
                             String[][] numeros, String destaque) {
        super(dono, titulo, true);
        setIconImages(Icones.imagensDaJanela());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        PainelFundo p = new PainelFundo();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(24, 34, 26, 34));

        FaixaResultado arte = new FaixaResultado(venceu);
        p.add(arte);
        p.add(Box.createVerticalStrut(17));
        p.add(centralizado(venceu?"OPERAÇÃO VITORIOSA":"OPERAÇÃO ENCERRADA", 12, Font.BOLD, venceu?Tema.DESTAQUE:Tema.AMBAR));
        p.add(Box.createVerticalStrut(5));
        p.add(centralizado(titulo.toUpperCase(), 30, Font.BOLD, venceu ? Tema.VERDE : Tema.VERMELHO));
        p.add(Box.createVerticalStrut(12));
        for (String m : mensagens) {
            p.add(centralizado(m, 14, Font.PLAIN, Tema.TEXTO_SUAVE));
            p.add(Box.createVerticalStrut(4));
        }
        if (destaque != null) {
            p.add(Box.createVerticalStrut(8));
            Pilula pilula = new Pilula(0);
            pilula.set(destaque, Tema.LARANJA, new Color(0x2B1B00));
            pilula.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(pilula);
        }
        p.add(Box.createVerticalStrut(10));
        String classificacao = classificar(venceu, numeros);
        JLabel seloClasse = centralizado("CLASSIFICAÇÃO TÁTICA  /  " + classificacao, 13,
                Font.BOLD, venceu ? Tema.DESTAQUE : Tema.AMBAR);
        seloClasse.setPreferredSize(new Dimension(510,25));
        seloClasse.setMaximumSize(new Dimension(510,25));
        seloClasse.setText("CLASSIFICAÇÃO TÁTICA  /  ANALISANDO MISSÃO...");
        p.add(seloClasse);
        animacaoClasse = new Timer(660, e -> {
            seloClasse.setText("CLASSIFICAÇÃO TÁTICA  /  " + classificacao);
            ((Timer)e.getSource()).stop();
        });
        animacaoClasse.setRepeats(false);
        addWindowListener(new WindowAdapter(){
            @Override public void windowOpened(WindowEvent e){ animacaoClasse.restart(); }
            @Override public void windowClosed(WindowEvent e){ animacaoClasse.stop(); }
        });
        p.add(Box.createVerticalStrut(10));

        JPanel painelNumeros = new JPanel(new GridLayout(1, numeros.length, 14, 0));
        painelNumeros.setOpaque(false);
        painelNumeros.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelNumeros.setPreferredSize(new Dimension(numeros.length * 176 + (numeros.length - 1) * 14, 80));
        painelNumeros.setMaximumSize(new Dimension(numeros.length * 176 + (numeros.length - 1) * 14, 80));
        for (String[] n : numeros) painelNumeros.add(estatistica(n[0], n[1]));   
        p.add(painelNumeros);
        p.add(Box.createVerticalStrut(18));

        JPanel botoes = new JPanel(new GridLayout(1, 3, 12, 0));
        botoes.setOpaque(false);
        botoes.setAlignmentX(Component.CENTER_ALIGNMENT);
        botoes.add(botao(new BotaoEstilizado("Jogar novamente", Tema.AZUL), JOGAR_NOVAMENTE));
        botoes.add(botao(new BotaoEstilizado("Trocar nível", new Color(0x197D86)), TROCAR_NIVEL));
        botoes.add(botao(new BotaoEstilizado("Sair", Tema.SAIR), SAIR));
        p.add(botoes);

        setContentPane(p);
        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    public static int mostrar(JFrame dono, boolean venceu, String titulo, String[] mensagens,
                              int pontos, String tempo, String destaque) {
        return mostrar(dono, venceu, titulo, mensagens,
                new String[][]{{String.valueOf(pontos), "PONTUAÇÃO"}, {tempo, "TEMPO"}}, destaque);
    }

    public static int mostrar(JFrame dono, boolean venceu, String titulo, String[] mensagens,
                              String[][] numeros, String destaque) {
        DialogoResultado d = new DialogoResultado(dono, venceu, titulo, mensagens, numeros, destaque);
        d.setVisible(true);
        return d.escolha;
    }

    private static String classificar(boolean venceu,String[][] numeros) {
        if(!venceu) return "D  ·  MISSÃO NÃO CONCLUÍDA";
        int precisao=0;
        for(String[] d:numeros)if(d.length>1 && "PRECISÃO".equals(d[1])){
            try {precisao=Integer.parseInt(d[0].replace("%",""));} catch(NumberFormatException ignorada) { }
        }
        if(precisao>=95)return "S  ·  COMANDO DE ELITE";
        if(precisao>=80)return "A  ·  EXCELENTE";
        if(precisao>=60)return "B  ·  BOM DESEMPENHO";
        return "C  ·  MISSÃO CONCLUÍDA";
    }

    private JLabel centralizado(String texto, int tamanho, int estilo, Color cor) {
        JLabel r = new JLabel(texto, SwingConstants.CENTER);
        r.setFont(Tema.fonte(estilo, tamanho));
        r.setForeground(cor);
        r.setAlignmentX(Component.CENTER_ALIGNMENT);
        return r;
    }

    private JPanel estatistica(String valor, String legenda) {
        Cartao c = new Cartao(12);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(BorderFactory.createEmptyBorder(8, 12, 16, 12));
        c.setMinimumSize(new Dimension(176,80));
        c.setPreferredSize(new Dimension(176,80));
        c.setMaximumSize(new Dimension(176,80));
        c.add(Box.createVerticalGlue());
        NumeroGrande n = new NumeroGrande(30, NumeroGrande.CENTRO);
        n.set(valor, "", Tema.TEXTO);
        n.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.add(n);
        c.add(Box.createVerticalStrut(3));
        JLabel rot = centralizado(legenda, 11, Font.BOLD, Tema.TEXTO_SUAVE);
        rot.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.add(rot);
        c.add(Box.createVerticalGlue());
        return c;
    }

    private BotaoEstilizado botao(BotaoEstilizado b, final int opcao) {
        b.setPreferredSize(new Dimension(176, 46));
        b.addActionListener(e -> {
            escolha = opcao;
            dispose();
        });
        return b;
    }
}
