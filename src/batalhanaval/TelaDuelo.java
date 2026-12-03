package batalhanaval;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class TelaDuelo extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int ALTURA_FIXA = 366;
    private static final int LARGURA_FIXA = 200;

    private final Nivel nivel;
    private final String nomeJogador;
    private final int casa;                 
    private Tabuleiro meu;                  
    private Tabuleiro dele;                 
    private Pontuacao ptsEu;
    private Pontuacao ptsRobo;
    private Robo robo;
    private boolean fimDeJogo;
    private boolean ocupado;                
    private int geracao;                    
    private int tirosEu;
    private int tirosRobo;
    private long inicioMs;                  
    private long tempoMs;

    private final JLabel[][] campoMeu;
    private final CasaBotao[][] campoDele;
    private final Timer relogio = new Timer(500, e -> atualizarTempo());

    private final NumeroGrande nEu = new NumeroGrande(40, NumeroGrande.ESQUERDA);
    private final NumeroGrande nRobo = new NumeroGrande(40, NumeroGrande.DIREITA);
    private final Pilula pilulaVez = new Pilula(190);
    private final JLabel lblTempo = Tema.rotulo(" ", Font.BOLD, 17, Tema.TEXTO);
    private final JLabel lblRecorde = Tema.rotulo(" ", Font.PLAIN, 12, Tema.TEXTO_SUAVE);
    private final JLabel lblInfoMeu = Tema.rotulo(" ", Font.PLAIN, 13, Tema.TEXTO_SUAVE);
    private final JLabel lblInfoDele = Tema.rotulo(" ", Font.PLAIN, 13, Tema.TEXTO_SUAVE);
    private final IndicadorFrota indMeu;
    private final IndicadorFrota indDele;
    private final BarraStatus status = new BarraStatus();
    private EfeitosCombate efeitos;
    private Cartao cartaoMeu;
    private Cartao cartaoDele;
    private BotaoEstilizado btnDica;
    private BotaoSom btnSom;

    private final ImageIcon iconeDesconhecido;
    private final ImageIcon iconeAgua;
    private final ImageIcon iconeDica;
    private final ImageIcon[] quadrosExplosao;
    private final ImageIcon[] quadrosAgua;

    public TelaDuelo(Nivel nivel) {
        this(nivel, "Jogador");
    }

    public TelaDuelo(Nivel nivel, String nomeJogador) {
        this(nivel, Tema.casaQueCabe(nivel.getTamanho(), ALTURA_FIXA, LARGURA_FIXA, 2, 32, 64),
                nomeJogador);
    }

    TelaDuelo(Nivel nivel, int casa) {
        this(nivel, casa, "Jogador");
    }

    TelaDuelo(Nivel nivel, int casa, String nomeJogador) {
        super("Batalha Naval - " + nomeJogador + " contra o robô - Nível " + nivel.getNome());
        this.nivel = nivel;
        this.nomeJogador = nomeJogador;
        this.casa = casa;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(Icones.imagensDaJanela());

        iconeDesconhecido = Icones.desconhecido(casa);
        iconeAgua = Icones.agua(casa);
        iconeDica = Icones.dica(casa);
        quadrosExplosao = new ImageIcon[]{
            Icones.explosao(casa, 1), Icones.explosao(casa, 2), Icones.explosao(casa, 3)
        };
        quadrosAgua = new ImageIcon[]{Icones.respingo(casa, 1), Icones.respingo(casa, 2)};

        int n = nivel.getTamanho();
        campoMeu = new JLabel[n][n];
        campoDele = new CasaBotao[n][n];
        indMeu = new IndicadorFrota(nivel.getTotalEmbarcacoes());
        indDele = new IndicadorFrota(nivel.getTotalEmbarcacoes());

        PainelFundo raiz = new PainelFundo();
        raiz.setLayout(new BorderLayout(0, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel topo = new JPanel();
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        JComponent cabecalho = criarCabecalho();
        cabecalho.setAlignmentX(Component.LEFT_ALIGNMENT);
        topo.add(cabecalho);
        topo.add(Box.createVerticalStrut(10));
        topo.add(criarPlacar());
        raiz.add(topo, BorderLayout.NORTH);

        cartaoMeu = criarLado("FROTA ALIADA  //  DEFESA", lblInfoMeu, indMeu, criarGradeMeu(n));
        cartaoDele = criarLado("FROTA INIMIGA  //  ATAQUE", lblInfoDele, indDele, criarGradeDele(n));
        JPanel campos = new JPanel(new GridLayout(1, 2, 16, 0));
        campos.setOpaque(false);
        campos.add(cartaoMeu);
        campos.add(cartaoDele);
        raiz.add(campos, BorderLayout.CENTER);
        raiz.add(status, BorderLayout.SOUTH);

        setContentPane(raiz);
        efeitos = new EfeitosCombate(this);
        novoJogo();
        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent event) {
                SwingUtilities.invokeLater(() -> prepararFrota());
            }
        });
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }


    private JComponent criarCabecalho() {
        btnDica = barra(BotaoEstilizado.contorno("Dica (3)"), 88);
        btnDica.addActionListener(e -> pedirDica());
        btnSom = new BotaoSom();
        barra(btnSom, 142);
        BotaoEstilizado novo = barra(new BotaoEstilizado("Novo jogo", Tema.AZUL), 98);
        novo.addActionListener(e -> {
            if (DialogoConfirmacao.mostrar(this, "Novo jogo",
                    "A partida atual será encerrada. Deseja iniciar um novo duelo?")) {
                novoJogo();
                SwingUtilities.invokeLater(() -> prepararFrota());
            }
        });
        BotaoEstilizado ajuda = barra(BotaoEstilizado.contorno("Ajuda"), 70);
        ajuda.addActionListener(e -> DialogoAjuda.mostrar(this));
        BotaoEstilizado menu = barra(BotaoEstilizado.contorno("Menu"), 68);
        menu.addActionListener(e -> {
            if (DialogoConfirmacao.mostrar(this, "Voltar ao menu",
                    "A partida atual será encerrada. Deseja voltar ao menu?")) voltarMenu();
        });
        String n = nivel.getTamanho() + "x" + nivel.getTamanho();
        return new Cabecalho(nivel.getNome() + "  ·  " + n + "  ·  Duelo  ·  " + nomeJogador,
                btnDica, btnSom, novo, ajuda, menu);
    }

    private static BotaoEstilizado barra(BotaoEstilizado b, int largura) {
        b.setFont(Tema.fonte(Font.BOLD, 12));
        b.setPreferredSize(new Dimension(largura, 36));
        return b;
    }

    private Cartao criarPlacar() {
        Cartao c = new Cartao(12);
        c.setLayout(new BorderLayout(16, 0));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.fixarAltura();

        JPanel esq = new JPanel();
        esq.setBorder(BorderFactory.createEmptyBorder(8, 20, 0, 0));
        esq.setOpaque(false);
        esq.setLayout(new BoxLayout(esq, BoxLayout.Y_AXIS));
        JLabel voce = legenda(nomeFormatado(), SwingConstants.LEFT);
        voce.setAlignmentX(Component.LEFT_ALIGNMENT);
        nEu.setAlignmentX(Component.LEFT_ALIGNMENT);
        esq.add(Box.createVerticalGlue());
        esq.add(voce);
        esq.add(Box.createVerticalStrut(2));
        esq.add(nEu);
        esq.add(Box.createVerticalGlue());

        JPanel dir = new JPanel();
        dir.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 20));
        dir.setOpaque(false);
        dir.setLayout(new BoxLayout(dir, BoxLayout.Y_AXIS));
        JLabel roboLabel = legenda("ROBÔ", SwingConstants.RIGHT);
        roboLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        nRobo.setAlignmentX(Component.RIGHT_ALIGNMENT);
        dir.add(Box.createVerticalGlue());
        dir.add(roboLabel);
        dir.add(Box.createVerticalStrut(2));
        dir.add(nRobo);
        dir.add(Box.createVerticalGlue());

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        pilulaVez.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTempo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblRecorde.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(Box.createVerticalGlue());
        centro.add(pilulaVez);
        centro.add(Box.createVerticalStrut(6));
        centro.add(lblTempo);
        centro.add(Box.createVerticalStrut(1));
        centro.add(lblRecorde);
        centro.add(Box.createVerticalGlue());

        c.add(esq, BorderLayout.WEST);
        c.add(centro, BorderLayout.CENTER);
        c.add(dir, BorderLayout.EAST);
        return c;
    }

    private JLabel legenda(String texto, int alinhamento) {
        JLabel l = Tema.rotulo(texto, Font.BOLD, 12, Tema.TEXTO_SUAVE);
        l.setHorizontalAlignment(alinhamento);
        return l;
    }

    private Cartao criarLado(String titulo, JLabel info, IndicadorFrota indicador, JPanel grade) {
        Cartao c = new Cartao(16);
        c.setLayout(new BorderLayout(0, 10));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Tema.rotulo(titulo, Font.BOLD, 16, Tema.TEXTO));
        textos.add(info);
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(textos, BorderLayout.WEST);
        cab.add(indicador, BorderLayout.EAST);
        c.add(cab, BorderLayout.NORTH);

        JPanel centro = new MolduraSetor(nivel.getTamanho(), true);
        centro.add(grade);
        c.add(centro, BorderLayout.CENTER);
        return c;
    }

    private JPanel criarGradeMeu(int n) {
        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) {
                JLabel x = new MarcadorDefesa();
                x.setOpaque(false);
                x.setHorizontalAlignment(SwingConstants.CENTER);
                x.setPreferredSize(new Dimension(casa, casa));
                campoMeu[l][c] = x;
            }
        }
        return PainelGrade.montar(campoMeu, 13);
    }

    private JPanel criarGradeDele(int n) {
        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) {
                final int linha = l;
                final int coluna = c;
                CasaBotao b = new CasaBotao(casa);
                b.setCoordenada("" + (char)('A'+coluna) + (linha+1));
                b.setCondicao(() -> !ocupado && !fimDeJogo);
                b.addActionListener(e -> atirarNoRobo(linha, coluna));
                campoDele[l][c] = b;
            }
        }
        return PainelGrade.montar(campoDele, 13);
    }

    private void atualizarCasas() {
        for (CasaBotao[] linha : campoDele) {
            for (CasaBotao b : linha) b.atualizar();
        }
    }


    private void novoJogo() {
        geracao++;
        if (efeitos != null) efeitos.cancelar();
        meu = new Tabuleiro(nivel, true);
        dele = new Tabuleiro(nivel, true);
        ptsEu = new Pontuacao();
        ptsRobo = new Pontuacao();
        robo = new Robo(nivel.getTamanho());
        fimDeJogo = false;
        ocupado = true;  
        tirosEu = 0;
        tirosRobo = 0;
        relogio.stop();
        inicioMs = 0;
        tempoMs = 0;

        int n = nivel.getTamanho();
        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) {
                campoDele[l][c].setIcon(iconeDesconhecido);
                campoDele[l][c].setLivre(true);
                campoMeu[l][c].setIcon(iconeDesconhecido);
                ((MarcadorDefesa)campoMeu[l][c]).pararMira();
            }
        }
        for (Embarcacao e : meu.getFrota()) {
            java.util.List<int[]> pos = e.getPosicoes();
            for (int i = 0; i < pos.size(); i++) {
                campoMeu[pos.get(i)[0]][pos.get(i)[1]].setIcon(ArteFrota.icone(casa, e, i, 0));
            }
        }
        mensagem("Prepare sua frota, " + nomeJogador + ", antes de começar a batalha.", BarraStatus.Tipo.INFO);
        destacarVez(true);
        atualizarPlacar();
        atualizarTempo();
        atualizarRecorde();
    }

    private void prepararFrota() {
        if (!isShowing()) return;
        Tabuleiro escolhido = DialogoPosicionamento.mostrar(this, nivel, casa);
        if (escolhido == null) {
            if (DialogoConfirmacao.mostrar(this, "Voltar ao menu",
                    "A preparação do duelo será cancelada. Deseja voltar ao menu?")) voltarMenu();
            else SwingUtilities.invokeLater(() -> prepararFrota());
            return;
        }
        meu = escolhido;
        int n = nivel.getTamanho();
        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) campoMeu[l][c].setIcon(iconeDesconhecido);
        }
        for (Embarcacao embarcacao : meu.getFrota()) {
            java.util.List<int[]> posicoes = embarcacao.getPosicoes();
            for (int i = 0; i < posicoes.size(); i++) {
                campoMeu[posicoes.get(i)[0]][posicoes.get(i)[1]].setIcon(ArteFrota.icone(casa, embarcacao, i, 0));
            }
        }
        ocupado = false;
        destacarVez(true);
        atualizarCasas();
        atualizarPlacar();
        mensagem("Sua vez! Clique em uma casa do campo do robô para atirar.", BarraStatus.Tipo.INFO);
    }

    private void voltarMenu() {
        geracao++;
        if (efeitos != null) efeitos.cancelar();
        relogio.stop();
        new TelaInicial().setVisible(true);
        dispose();
    }

    private void atirarNoRobo(final int l, final int c) {
        if (fimDeJogo || ocupado) return;

        String coord = coordenada(l, c);
        final Resultado r = dele.atirar(l, c);
        if (r.getTipo() == Resultado.Tipo.REPETIDO) {
            mensagem("Você já atirou em " + coord + ". Escolha outra posição.", BarraStatus.Tipo.ALERTA);
            return;
        }
        campoDele[l][c].setLivre(false);
        efeitos.disparar(campoDele[l][c], r.getTipo());
        if (inicioMs == 0) {
            inicioMs = System.currentTimeMillis();
            relogio.start();
        }
        ocupado = true;
        atualizarCasas();
        tirosEu++;
        int pontos = ptsEu.registrar(r);
        mensagem(textoTiro("Você", coord, r, pontos, ptsEu.getSequencia(), "do robô"), tipoDe(r));
        tocarSom(r);

        final boolean fim = dele.isVitoria();
        if (fim) {
            fimDeJogo = true;
            relogio.stop();
            tempoMs = System.currentTimeMillis() - inicioMs;
        }
        animar(true, l, c, quadrosPara(r), () -> {
            pintarResultado(true, l, c, r);
            atualizarPlacar();
            if (fim) esperarEFinalizar(true);
            else turnoDoRobo();
        });
        atualizarPlacar();
    }

    private void turnoDoRobo() {
        if (fimDeJogo) return;
        final int partida = geracao;
        destacarVez(false);
        Timer pensar = new Timer(340, e -> {
            if (partida == geracao) atacarComRobo();
        });
        pensar.setRepeats(false);
        pensar.start();
    }

    private void atacarComRobo() {
        if(fimDeJogo)return;
        int[] alvo = robo.escolher();
        final int l = alvo[0], c = alvo[1], partida=geracao;
        MarcadorDefesa visual = (MarcadorDefesa)campoMeu[l][c];
        visual.mirar();
        mensagem("ALERTA DE SONAR  •  Robô travou a mira em " + coordenada(l,c) + ".", BarraStatus.Tipo.ALERTA);
        Timer confirmar=new Timer(440,e->{
            visual.pararMira();
            if(partida==geracao && !fimDeJogo)dispararRobo(l,c);
        });
        confirmar.setRepeats(false); confirmar.start();
    }

    private void dispararRobo(int l,int c) {
        final Resultado r = meu.atirar(l, c);
        efeitos.disparar(campoMeu[l][c], r.getTipo());
        robo.informar(l, c, r);
        tirosRobo++;
        int pontos = ptsRobo.registrar(r);
        mensagem(textoTiro("O robô", coordenada(l, c), r, pontos, ptsRobo.getSequencia(), "seu"), tipoDe(r));
        tocarSom(r);

        final boolean fim = meu.isVitoria();
        if (fim) {
            fimDeJogo = true;
            relogio.stop();
            tempoMs = System.currentTimeMillis() - inicioMs;
        }
        animar(false, l, c, quadrosPara(r), () -> {
            pintarResultado(false, l, c, r);
            atualizarPlacar();
            if (fim) {
                esperarEFinalizar(false);
            } else {
                ocupado = false;
                destacarVez(true);
            }
        });
        atualizarPlacar();
    }

    private void pedirDica() {
        if (fimDeJogo || ocupado) return;
        if (dele.getDicasRestantes() <= 0) {
            mensagem("Você já usou todas as dicas desta partida.", BarraStatus.Tipo.ALERTA);
            return;
        }
        if (ptsEu.getPontos() < Pontuacao.CUSTO_DICA) {
            mensagem("A dica custa " + Pontuacao.CUSTO_DICA + " pontos. Você ainda não tem pontos suficientes.",
                    BarraStatus.Tipo.ALERTA);
            return;
        }
        int[] pos = dele.revelarDica();
        if (pos == null) {
            mensagem("Não há mais dicas disponíveis.", BarraStatus.Tipo.ALERTA);
            return;
        }
        ptsEu.gastarDica();
        campoDele[pos[0]][pos[1]].setIcon(iconeDica);
        campoDele[pos[0]][pos[1]].marcarResultado(4);
        mensagem("Dica: há uma embarcação do robô em " + coordenada(pos[0], pos[1])
                + ".  -" + Pontuacao.CUSTO_DICA + " pts", BarraStatus.Tipo.ALERTA);
        Sons.dica();
        atualizarPlacar();
    }


    private void pintar(boolean noRobo, int l, int c, ImageIcon icone) {
        if (noRobo) campoDele[l][c].setIcon(icone);
        else campoMeu[l][c].setIcon(icone);
    }

    private void pintarResultado(boolean noRobo, int l, int c, Resultado r) {
        switch (r.getTipo()) {
            case AGUA:
                pintar(noRobo, l, c, iconeAgua);
                if(noRobo)campoDele[l][c].marcarResultado(1);
                break;
            case ACERTO:
                pintar(noRobo, l, c, ArteFrota.icone(casa,r.getEmbarcacao(),indice(r.getEmbarcacao(),l,c),1));
                if(noRobo)campoDele[l][c].marcarResultado(2);
                break;
            case AFUNDOU:
                int i = 0;
                for (int[] pos : r.getEmbarcacao().getPosicoes()) {
                    pintar(noRobo, pos[0], pos[1], ArteFrota.icone(casa,r.getEmbarcacao(),i++,2));
                    if(noRobo){campoDele[pos[0]][pos[1]].marcarResultado(3); campoDele[pos[0]][pos[1]].destacarAfundamento();}
                }
                break;
            default:
                break;
        }
    }

    private static int indice(Embarcacao e,int l,int c) {
        java.util.List<int[]> pos=e.getPosicoes();
        for(int i=0;i<pos.size();i++) if(pos.get(i)[0]==l && pos.get(i)[1]==c) return i;
        return 0;
    }

    private ImageIcon[] quadrosPara(Resultado r) {
        return r.getTipo() == Resultado.Tipo.AGUA ? quadrosAgua : quadrosExplosao;
    }

    private BarraStatus.Tipo tipoDe(Resultado r) {
        switch (r.getTipo()) {
            case AGUA:
                return BarraStatus.Tipo.AGUA;
            case ACERTO:
                return BarraStatus.Tipo.ACERTO;
            default:
                return BarraStatus.Tipo.AFUNDOU;
        }
    }

    private void tocarSom(Resultado r) {
        Sons.lancamento();
        final int idAudio=geracao;
        Timer impacto=new Timer(340, e -> {
            if(idAudio!=geracao) return;
            switch(r.getTipo()) {
                case AGUA: Sons.agua(); break;
                case ACERTO: Sons.embarcacao(); break;
                case AFUNDOU: Sons.bomba(); break;
                default: break;
            }
        });
        impacto.setRepeats(false); impacto.start();
    }

    private void animar(final boolean noRobo, final int l, final int c, final ImageIcon[] quadros,
                        final Runnable aoTerminar) {
        final int partida = geracao;
        final int[] atual = {0};
        final long inicioAnimacao=System.nanoTime();
        pintar(noRobo, l, c, quadros[0]);
        final Timer animacao = new Timer(100, null);
        animacao.addActionListener(e -> {
            if (partida != geracao) {
                animacao.stop();
                return;
            }
            atual[0]++;
            if (atual[0] < quadros.length) {
                pintar(noRobo, l, c, quadros[atual[0]]);
            } else if (System.nanoTime()-inicioAnimacao >= 960_000_000L) {
                animacao.stop();
                aoTerminar.run();
            }
        });
        animacao.start();
    }

    private String textoTiro(String quem, String coord, Resultado r, int pontos, int sequencia, String posse) {
        String pts = (pontos > 0) ? "  +" + pontos + " pts" : (pontos < 0 ? "  " + pontos + " pts" : "");
        String seq = (sequencia >= 2) ? "  Sequência de " + sequencia + "!" : "";
        if (r.getTipo() == Resultado.Tipo.AGUA) {
            return quem + " atirou em " + coord + ": água." + pts;
        }
        String nome = r.getEmbarcacao().getTipo().getNome();
        String alvo = posse.equals("seu") ? "o seu " + nome : "o " + nome + " do robô";
        String verbo = (r.getTipo() == Resultado.Tipo.ACERTO) ? " acertou " : " afundou ";
        return quem + verbo + alvo + " em " + coord + "!" + pts + seq;
    }

    private void destacarVez(boolean suaVez) {
        cartaoDele.setRealce(suaVez);                 
        cartaoMeu.setRealce(!suaVez);
        if (suaVez) pilulaVez.set("SUA VEZ", Tema.DESTAQUE, Color.WHITE);
        else pilulaVez.set("VEZ DO ROBÔ", new Color(0x92613C), Color.WHITE);
        atualizarCasas();
    }


    private int emPe(Tabuleiro t) {
        int afundadas = 0;
        for (TipoEmbarcacao tipo : TipoEmbarcacao.values()) afundadas += t.contarAfundadas(tipo);
        return nivel.getTotalEmbarcacoes() - afundadas;
    }

    private int partesIntactas(Tabuleiro t) {
        return t.getTotalPartes() - t.getPartesAtingidas();
    }

    private void atualizarPlacar() {
        int total = nivel.getTotalEmbarcacoes();
        int eu = ptsEu.getPontos();
        int ro = ptsRobo.getPontos();
        nEu.set(String.valueOf(eu), "pts", eu >= ro ? Tema.TEXTO : Tema.TEXTO_SUAVE);     
        nRobo.set(String.valueOf(ro), "pts", ro >= eu ? Tema.TEXTO : Tema.TEXTO_SUAVE);
        lblInfoMeu.setText("Frota " + emPe(meu) + "/" + total + "  ·  Robô: " + tirosRobo + " tiros");
        lblInfoDele.setText("Frota " + emPe(dele) + "/" + total + "  ·  Seus tiros: " + tirosEu);
        indMeu.setAfundadas(total - emPe(meu));
        indDele.setAfundadas(total - emPe(dele));
        btnDica.setText("Dica (" + dele.getDicasRestantes() + ")");
    }

    private void atualizarTempo() {
        if (inicioMs > 0 && !fimDeJogo) tempoMs = System.currentTimeMillis() - inicioMs;
        lblTempo.setText(formatarTempo(tempoMs));
        lblTempo.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void atualizarRecorde() {
        long[] r = Recordes.getContraRobo(nivel);
        lblRecorde.setText(r == null ? "Recorde: nenhum ainda"
                : "Recorde: " + r[0] + " pts (" + formatarTempo(r[1]) + ")");
        lblRecorde.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private static String formatarTempo(long ms) {
        long s = ms / 1000;
        return String.format("%02d:%02d", s / 60, s % 60);
    }

    private static String coordenada(int linha, int coluna) {
        return "" + (char) ('A' + coluna) + (linha + 1);
    }

    private void mensagem(String texto, BarraStatus.Tipo tipo) {
        status.mostrar(texto, tipo);
    }

    private void esperarEFinalizar(final boolean venceuJogador) {
        final int partida = geracao;
        Timer pausa = new Timer(720, e -> {
            if (partida == geracao) finalizar(venceuJogador);
        });
        pausa.setRepeats(false);
        pausa.start();
    }

    private void finalizar(boolean venceuJogador) {
        String titulo;
        String[] mensagens;
        String destaque = null;
        int bonus;
        if (venceuJogador) {
            int intactas = partesIntactas(meu);
            bonus = ptsEu.bonusDuelo(intactas);
            if (Recordes.registrarContraRobo(nivel, ptsEu.getPontos(), tempoMs)) {
                destaque = "Novo recorde contra o robô neste nível!";
            }
            Sons.vitoria();
            titulo = "Vitória, " + nomeJogador + "!";
            mensagens = new String[]{
                nomeJogador + " afundou toda a frota do robô com " + tirosEu + " tiros.",
                "Bônus: +" + bonus + " pts (" + Pontuacao.BONUS_VITORIA_DUELO + " pela vitória e "
                        + (intactas * Pontuacao.BONUS_PARTE_INTACTA) + " pela sua frota que sobreviveu)"
            };
        } else {
            int intactas = partesIntactas(dele);
            bonus = ptsRobo.bonusDuelo(intactas);
            for (Embarcacao e : dele.getFrota()) {         
                for (int[] pos : e.getPosicoes()) {
                    if (!dele.foiAtingida(pos[0], pos[1])) campoDele[pos[0]][pos[1]].setIcon(ArteFrota.icone(casa,e,indice(e,pos[0],pos[1]),3));
                }
            }
            Sons.derrota();
            titulo = "Derrota, " + nomeJogador + "!";
            mensagens = new String[]{
                "O robô afundou toda a frota de " + nomeJogador + ".",
                "Bônus do robô: +" + bonus + " pts (" + Pontuacao.BONUS_VITORIA_DUELO + " pela vitória e "
                        + (intactas * Pontuacao.BONUS_PARTE_INTACTA) + " pela frota dele que sobreviveu)"
            };
        }
        atualizarPlacar();
        atualizarTempo();
        atualizarRecorde();
        cartaoMeu.setRealce(false);
        cartaoDele.setRealce(false);
        pilulaVez.set(venceuJogador ? "VOCÊ VENCEU" : "O ROBÔ VENCEU",
                venceuJogador ? Tema.VERDE : Tema.VERMELHO, Color.WHITE);
        if (venceuJogador) mensagem("Vitória! Você afundou a frota do robô.", BarraStatus.Tipo.VITORIA);
        else mensagem("Derrota: o robô afundou a frota de " + nomeJogador + ".", BarraStatus.Tipo.DERROTA);

        int precisao = tirosEu == 0 ? 0 : (int)Math.round(100.0 * dele.getPartesAtingidas() / tirosEu);
        String[][] numeros = {
            {String.valueOf(ptsEu.getPontos()), nomeFormatado()},
            {String.valueOf(ptsRobo.getPontos()), "ROBÔ"},
            {precisao + "%", "PRECISÃO"},
            {formatarTempo(tempoMs), "TEMPO"}
        };
        int op = DialogoResultado.mostrar(this, venceuJogador, titulo, mensagens, numeros, destaque);
        if (op == DialogoResultado.JOGAR_NOVAMENTE) novoJogo();
        else if (op == DialogoResultado.TROCAR_NIVEL) voltarMenu();
        else if (op == DialogoResultado.SAIR) System.exit(0);
    }

    private String nomeFormatado() {
        String nome = nomeJogador.toUpperCase(java.util.Locale.ROOT);
        return "<html>" + nome.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") + "</html>";
    }
}
