package batalhanaval;

import java.awt.*;
import javax.swing.*;

public class TelaInicial extends JFrame {
    private static final long serialVersionUID = 1L;
    public TelaInicial(){
        super("BATALHA NAVAL  |  Comando Atlântico");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(Icones.imagensDaJanela());
        PainelFundo fundo=new PainelFundo();
        fundo.setLayout(new BorderLayout(0,8));
        fundo.setBorder(BorderFactory.createEmptyBorder(12,22,10,22));
        fundo.add(criarTopo(),BorderLayout.NORTH);
        JPanel corpo=new JPanel(new BorderLayout(0,8));corpo.setOpaque(false);
        corpo.add(criarHeroi(),BorderLayout.NORTH);
        JPanel modos=new JPanel(new GridLayout(1,2,14,0));modos.setOpaque(false);
        modos.add(criarModo("01 / CAMPANHA SOLO","Operação caça à frota",
                "Localize cada embarcação antes que a sua munição acabe.",false));
        modos.add(criarModo("02 / DUELO TÁTICO","Enfrente a inteligência rival",
                "Dois arsenais. Tiros alternados. Um único vencedor.",true));
        corpo.add(modos,BorderLayout.CENTER);
        fundo.add(corpo,BorderLayout.CENTER);
        fundo.add(criarRodape(),BorderLayout.SOUTH);
        setContentPane(fundo);
        Rectangle disp=Tema.areaUtil();
        setSize(Math.min(1150,disp.width-40),Math.min(700,disp.height-18));
        setMinimumSize(new Dimension(Math.min(880,disp.width),Math.min(635,disp.height)));
        setLocationRelativeTo(null);
    }
    private JComponent criarTopo(){
        JPanel p=new JPanel(new BorderLayout());p.setOpaque(false);
        JPanel marca=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));marca.setOpaque(false);
        marca.add(new JLabel(Icones.logo(35,Tema.DESTAQUE)));
        JPanel titulos=new JPanel();titulos.setOpaque(false);titulos.setLayout(new BoxLayout(titulos,BoxLayout.Y_AXIS));
        JLabel principal = Tema.rotulo("BATALHA NAVAL",Font.BOLD,20,Tema.TEXTO);
        principal.setFont(Tema.fonteTitulo(Font.BOLD,20));
        titulos.add(principal);
        titulos.add(Tema.rotulo("COMANDO ATLÂNTICO  /  TACTICAL WARFARE",Font.BOLD,10,Tema.TEXTO_SUAVE));
        marca.add(titulos);p.add(marca,BorderLayout.WEST);
        p.add(new SinalMaritimo(),BorderLayout.EAST);
        return p;
    }
    private JComponent criarHeroi(){
        CenaNaval cena=new CenaNaval();cena.setPreferredSize(new Dimension(900,187));
        JPanel texto=new JPanel();texto.setOpaque(false);
        texto.setBorder(BorderFactory.createEmptyBorder(16,30,12,0));
        texto.setLayout(new BoxLayout(texto,BoxLayout.Y_AXIS));
        JLabel tag=Tema.rotulo("NOVA MISSÃO DISPONÍVEL",Font.BOLD,11,Tema.AMBAR);
        texto.add(tag);texto.add(Box.createVerticalStrut(7));
        JLabel titulo=Tema.rotulo("DOMINE OS MARES.",Font.BOLD,33,Tema.TEXTO);
        titulo.setFont(Tema.fonteTitulo(Font.BOLD,33));
        texto.add(titulo);texto.add(Box.createVerticalStrut(4));
        texto.add(Tema.rotulo("ENCONTRE. ATAQUE. AFUNDE.",Font.BOLD,19,Tema.AZUL_CLARO));
        texto.add(Box.createVerticalStrut(7));
        texto.add(Tema.rotulo("Prepare seus radares. Sua estratégia define a vitória.",Font.PLAIN,13,Tema.TEXTO_SUAVE));
        texto.add(Box.createVerticalStrut(8));
        JPanel chips=new JPanel();
        chips.setOpaque(false);
        chips.setLayout(new BoxLayout(chips,BoxLayout.X_AXIS));
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.add(chip("03 NÍVEIS",Tema.AZUL_CLARO));
        chips.add(Box.createHorizontalStrut(7));
        chips.add(chip("05 TIPOS DE NAVIOS",Tema.AMBAR));
        chips.add(Box.createHorizontalStrut(7));
        chips.add(new ChipMissao("SONAR ATIVO",Tema.DESTAQUE,true));
        Dimension tamanhoChips=chips.getPreferredSize();
        chips.setPreferredSize(new Dimension(tamanhoChips.width,27));
        chips.setMinimumSize(new Dimension(tamanhoChips.width,27));
        chips.setMaximumSize(new Dimension(Integer.MAX_VALUE,27));
        texto.add(chips);cena.add(texto,BorderLayout.WEST);
        return cena;
    }
    private JComponent chip(String texto, Color acento) {
        return new ChipMissao(texto, acento);
    }
    private JComponent criarModo(String etiqueta,String titulo,String descricao,boolean robo){
        Cartao c=new Cartao(15);c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));
        c.setAcento(robo?Tema.DESTAQUE:Tema.AZUL_CLARO);
        c.add(Tema.rotulo(etiqueta,Font.BOLD,11,robo?Tema.DESTAQUE:Tema.AZUL_CLARO));
        c.add(Box.createVerticalStrut(4));
        c.add(Tema.rotulo(titulo,Font.BOLD,20,Tema.TEXTO));
        c.add(Box.createVerticalStrut(4));
        c.add(Tema.rotulo(descricao,Font.PLAIN,13,Tema.TEXTO_SUAVE));
        c.add(Box.createVerticalStrut(6));
        for(Nivel nivel:Nivel.values()){
            String mapa=nivel.getTamanho()+"×"+nivel.getTamanho();
            String sub=robo?mapa+"   •   "+nivel.getTotalEmbarcacoes()+" navios por lado"
                    :mapa+"   •   "+nivel.getTiros()+" disparos disponíveis";
            BotaoNivel b=new BotaoNivel(nivel.getNome(),sub,nivel.ordinal()+1);
            b.addActionListener(e->{
                String nome = pedirNome();
                if (nome == null) return;
                JFrame jogo=robo?new TelaDuelo(nivel, nome):new TelaJogo(nivel, nome);
                jogo.setVisible(true);dispose();
            });
            c.add(b);c.add(Box.createVerticalStrut(4));
        }
        c.add(Box.createVerticalGlue());
        c.add(new PainelResumoMissao(robo));
        return c;
    }
    private String pedirNome() {
        return DialogoNome.mostrar(this);
    }
    private JComponent criarRodape(){
        JPanel p=new JPanel(new BorderLayout());p.setOpaque(false);
        BotaoEstilizado ajuda=BotaoEstilizado.contorno("Manual de operações");
        ajuda.setFont(Tema.fonte(Font.BOLD,11));
        ajuda.setMargin(new Insets(4,7,4,7));
        ajuda.setPreferredSize(new Dimension(160,34));
        ajuda.addActionListener(e->DialogoAjuda.mostrar(this));
        JPanel esq=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));esq.setOpaque(false);esq.add(ajuda);
        p.add(esq,BorderLayout.WEST);
        BotaoSom som = new BotaoSom();
        som.setPreferredSize(new Dimension(150,36));
        JPanel dir=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));dir.setOpaque(false);dir.add(som);
        p.add(dir,BorderLayout.EAST);
        return p;
    }
}
