package batalhanaval;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

public class TelaJogo extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int ALTURA_FIXA = 310;
    private static final int LARGURA_FIXA = 430;

    private final Nivel nivel;
    private final String nomeJogador;
    private final int casa;
    private Tabuleiro tabuleiro;
    private Pontuacao pontuacao;
    private boolean fimDeJogo;
    private boolean animandoTiro; 
    private long inicioMs;   
    private long tempoMs;
    private int geracao;     

    private final CasaBotao[][] botoes;
    private final Timer relogio = new Timer(500, e -> atualizarTempo());

    private final NumeroGrande nTiros = new NumeroGrande(38, NumeroGrande.ESQUERDA);
    private final BarraProgresso barraTiros = new BarraProgresso();
    private final NumeroGrande nPontos = new NumeroGrande(38, NumeroGrande.ESQUERDA);
    private final NumeroGrande nTempo = new NumeroGrande(38, NumeroGrande.ESQUERDA);
    private final JLabel lblRecorde = Tema.rotulo(" ", Font.PLAIN, 13, Tema.TEXTO_SUAVE);
    private final JLabel lblPartes = Tema.rotulo(" ", Font.PLAIN, 13, Tema.TEXTO_SUAVE);
    private final Map<TipoEmbarcacao, LinhaFrota> linhasFrota = new EnumMap<>(TipoEmbarcacao.class);
    private final BarraStatus status = new BarraStatus();
    private RadarTatico radar;
    private EfeitosCombate efeitos;
    private final BarraProgresso barraCasco = new BarraProgresso();
    private BotaoEstilizado btnDica;
    private BotaoSom btnSom;

    private final ImageIcon iconeDesconhecido;
    private final ImageIcon iconeAgua;
    private final ImageIcon iconeDica;
    private final ImageIcon[] quadrosExplosao;
    private final ImageIcon[] quadrosAgua;

    public TelaJogo(Nivel nivel) {
        this(nivel, "Jogador");
    }

    public TelaJogo(Nivel nivel, String nomeJogador) {
        this(nivel, Tema.casaQueCabe(nivel.getTamanho(), ALTURA_FIXA, LARGURA_FIXA, 1, 32, 64),
                nomeJogador);
    }

    TelaJogo(Nivel nivel, int casa) {
        this(nivel, casa, "Jogador");
    }

    TelaJogo(Nivel nivel, int casa, String nomeJogador) {
        super("Batalha Naval - " + nomeJogador + " - Nível " + nivel.getNome());
        this.nivel = nivel;
        this.nomeJogador = nomeJogador;
        this.casa = casa;
        this.radar = new RadarTatico(nivel.getTamanho());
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
        botoes = new CasaBotao[n][n];

        PainelFundo raiz = new PainelFundo();
        raiz.setLayout(new BorderLayout(0, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        raiz.add(criarCabecalho(), BorderLayout.NORTH);

        JPanel meio = new JPanel(new BorderLayout(16, 0));
        meio.setOpaque(false);
        meio.add(criarCartaoTabuleiro(n), BorderLayout.CENTER);
        meio.add(criarLateral(), BorderLayout.EAST);
        raiz.add(meio, BorderLayout.CENTER);
        raiz.add(status, BorderLayout.SOUTH);

        setContentPane(raiz);
        efeitos = new EfeitosCombate(this);
        novoJogo();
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
                    "A partida atual será encerrada. Deseja iniciar um novo jogo?")) novoJogo();
        });
        BotaoEstilizado ajuda = barra(BotaoEstilizado.contorno("Ajuda"), 70);
        ajuda.addActionListener(e -> DialogoAjuda.mostrar(this));
        BotaoEstilizado menu = barra(BotaoEstilizado.contorno("Menu"), 68);
        menu.addActionListener(e -> {
            if (DialogoConfirmacao.mostrar(this, "Voltar ao menu",
                    "A partida atual será encerrada. Deseja voltar ao menu?")) voltarMenu();
        });
        String n = nivel.getTamanho() + "x" + nivel.getTamanho();
        return new Cabecalho(nivel.getNome() + "  ·  " + n + "  ·  Clássico  ·  " + nomeJogador,
                btnDica, btnSom, novo, ajuda, menu);
    }

    private static BotaoEstilizado barra(BotaoEstilizado b, int largura) {
        b.setFont(Tema.fonte(Font.BOLD, 12));
        b.setPreferredSize(new Dimension(largura, 36));
        return b;
    }

    private JComponent criarCartaoTabuleiro(int n) {
        Cartao c = new Cartao(18);
        c.setLayout(new BorderLayout(0, 12));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Tema.rotulo("SETOR DE OPERAÇÕES  //  CAMPO INIMIGO", Font.BOLD, 16, Tema.TEXTO));
        textos.add(Tema.rotulo("Selecione uma coordenada para lançar um torpedo", Font.PLAIN, 13, Tema.TEXTO_SUAVE));
        JPanel cabecalhoSetor = new JPanel(new BorderLayout(10, 0));
        cabecalhoSetor.setOpaque(false);
        cabecalhoSetor.add(textos, BorderLayout.WEST);
        JPanel marcas = new JPanel(new GridBagLayout());
        marcas.setOpaque(false);
        marcas.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        JPanel marcasEmpilhadas = new JPanel();
        marcasEmpilhadas.setOpaque(false);
        marcasEmpilhadas.setLayout(new BoxLayout(marcasEmpilhadas, BoxLayout.Y_AXIS));
        JLabel marcaSetor = Tema.rotulo("SETOR / " + n + "X" + n, Font.BOLD, 10, Tema.AZUL_CLARO);
        JLabel marcaMatriz = Tema.rotulo("MATRIZ / ALVO OCULTO", Font.BOLD, 10, Tema.TEXTO_SUAVE);
        marcaSetor.setAlignmentX(Component.RIGHT_ALIGNMENT);
        marcaMatriz.setAlignmentX(Component.RIGHT_ALIGNMENT);
        marcaSetor.setHorizontalAlignment(JLabel.RIGHT);
        marcaMatriz.setHorizontalAlignment(JLabel.RIGHT);
        marcasEmpilhadas.add(marcaSetor);
        marcasEmpilhadas.add(Box.createVerticalStrut(4));
        marcasEmpilhadas.add(marcaMatriz);
        marcas.add(marcasEmpilhadas);
        cabecalhoSetor.add(marcas, BorderLayout.EAST);
        c.add(cabecalhoSetor, BorderLayout.NORTH);

        for (int l = 0; l < n; l++) {
            for (int col = 0; col < n; col++) {
                final int linha = l;
                final int coluna = col;
                CasaBotao b = new CasaBotao(casa);
                b.setCoordenada("" + (char)('A'+coluna) + (linha+1));
                b.setCondicao(() -> !fimDeJogo && !animandoTiro);
                b.addActionListener(e -> atirar(linha, coluna));
                botoes[l][col] = b;
            }
        }
        JPanel centro = new MolduraSetor(nivel.getTamanho());
        centro.add(PainelGrade.montar(botoes, 14));
        c.add(centro, BorderLayout.CENTER);
        JPanel rodapeSetor = new JPanel(new BorderLayout(8, 0));
        rodapeSetor.setOpaque(false);
        rodapeSetor.add(criarLegenda(), BorderLayout.WEST);
        JLabel carta = Tema.rotulo("CARTA / ATIVA", Font.BOLD, 10, Tema.AZUL_CLARO);
        carta.setHorizontalAlignment(JLabel.RIGHT);
        rodapeSetor.add(carta, BorderLayout.EAST);
        c.add(rodapeSetor, BorderLayout.SOUTH);
        return c;
    }

    private JComponent criarLegenda() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.add(itemLegenda(Icones.agua(22), "Água"));
        p.add(Box.createHorizontalStrut(18));
        p.add(itemLegenda(Icones.acerto(22), "Acerto"));
        p.add(Box.createHorizontalStrut(18));
        p.add(itemLegenda(Icones.afundado(22), "Afundado"));
        p.add(Box.createHorizontalStrut(18));
        p.add(itemLegenda(Icones.dica(22), "Dica"));
        return p;
    }

    private JComponent itemLegenda(ImageIcon icone, String texto) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.add(new JLabel(icone));
        p.add(Box.createHorizontalStrut(6));
        p.add(Tema.rotulo(texto, Font.PLAIN, 13, Tema.TEXTO_SUAVE));
        return p;
    }

    private JComponent criarLateral() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JComponent largura = (JComponent) Box.createRigidArea(new Dimension(300, 0));
        largura.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(largura);
        p.add(criarCartaoRadar());
        p.add(Box.createVerticalStrut(10));
        p.add(criarCartaoTiros());
        p.add(Box.createVerticalStrut(10));
        p.add(criarCartaoPlacar());
        p.add(Box.createVerticalStrut(10));
        p.add(criarCartaoFrota());   
        return p;
    }

    private Cartao cartaoLateral(String legenda, boolean alturaFixa) {
        Cartao c = new Cartao(14);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (alturaFixa) c.fixarAltura();
        if (legenda != null) {
            c.add(Tema.rotulo(legenda, Font.BOLD, 11, Tema.TEXTO_SUAVE));
            c.add(Box.createVerticalStrut(2));
        }
        return c;
    }

    private Cartao criarCartaoRadar() {
        Cartao c = cartaoLateral("CENTRAL DE RASTREAMENTO", true);
        c.add(Box.createVerticalStrut(2));
        c.setAcento(Tema.DESTAQUE);
        c.add(radar);
        return c;
    }

    private Cartao criarCartaoTiros() {
        Cartao c = cartaoLateral("MUNIÇÃO DISPONÍVEL", true);
        c.setAcento(Tema.AZUL_CLARO);
        c.add(nTiros);
        c.add(Box.createVerticalStrut(6));
        c.add(barraTiros);
        return c;
    }

    private Cartao criarCartaoPlacar() {
        Cartao c = cartaoLateral(null, true);
        JPanel linha = new JPanel(new GridLayout(1, 2, 12, 0));
        linha.setOpaque(false);
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        linha.add(coluna("PONTOS", nPontos));
        linha.add(coluna("TEMPO", nTempo));
        c.add(linha);
        c.add(Box.createVerticalStrut(4));
        c.add(lblRecorde);
        return c;
    }

    private JPanel coluna(String legenda, JComponent conteudo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = Tema.rotulo(legenda, Font.BOLD, 11, Tema.TEXTO_SUAVE);
        p.add(l);
        conteudo.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(conteudo);
        return p;
    }

    private Cartao criarCartaoFrota() {
        Cartao c = cartaoLateral("SITUAÇÃO DA FROTA", false);
        c.add(lblPartes);
        c.add(Box.createVerticalStrut(5));
        c.add(barraCasco);
        c.add(Box.createVerticalStrut(9));
        for (TipoEmbarcacao tipo : TipoEmbarcacao.values()) {
            LinhaFrota linha = new LinhaFrota(tipo.getNome(), tipo.getTamanho(), nivel.getQuantidade(tipo));
            linhasFrota.put(tipo, linha);
            c.add(linha);
        }
        return c;
    }


    private void novoJogo() {
        geracao++;
        if (efeitos != null) efeitos.cancelar();
        tabuleiro = new Tabuleiro(nivel);
        radar.limpar();
        pontuacao = new Pontuacao();
        fimDeJogo = false;
        animandoTiro = false;
        relogio.stop();
        inicioMs = 0;
        tempoMs = 0;
        for (CasaBotao[] linha : botoes) {
            for (CasaBotao b : linha) {
                b.setIcon(iconeDesconhecido);
                b.setLivre(true);
            }
        }
        mensagem("COMANDO PRONTO  •  Selecione sua primeira coordenada para atacar.", BarraStatus.Tipo.INFO);
        atualizarPlacar();
        atualizarTempo();
        atualizarRecorde();
    }

    private void voltarMenu() {
        geracao++;
        if (efeitos != null) efeitos.cancelar();
        relogio.stop();
        new TelaInicial().setVisible(true);
        dispose();
    }

    private void atirar(final int l, final int c) {
        if (fimDeJogo || animandoTiro) return;

        String coord = coordenada(l, c);
        final Resultado r = tabuleiro.atirar(l, c);

        if (r.getTipo() == Resultado.Tipo.REPETIDO) {
            mensagem("Você já atirou em " + coord + ". Escolha outra posição.", BarraStatus.Tipo.ALERTA);
            return;
        }
        animandoTiro = true;
        botoes[l][c].setLivre(false);
        atualizarInteratividade();
        radar.marcar(l, c, r.getTipo() != Resultado.Tipo.AGUA);
        efeitos.disparar(botoes[l][c], r.getTipo());
        Sons.lancamento();
        final int idAudio=geracao;
        Timer impactoSonoro=new Timer(340, ev -> {
            if(idAudio!=geracao) return;
            if(r.getTipo()==Resultado.Tipo.AGUA) Sons.agua();
            else if(r.getTipo()==Resultado.Tipo.AFUNDOU) Sons.bomba();
            else Sons.embarcacao();
        });
        impactoSonoro.setRepeats(false); impactoSonoro.start();
        if (inicioMs == 0) {          
            inicioMs = System.currentTimeMillis();
            relogio.start();
        }

        int pontos = pontuacao.registrar(r);
        String sequencia = pontuacao.getSequencia() >= 2
                ? "  Sequência de " + pontuacao.getSequencia() + "!" : "";

        final boolean venceu = tabuleiro.isVitoria();
        final boolean fim = venceu || tabuleiro.isDerrota();
        if (fim) {
            fimDeJogo = true;
            relogio.stop();
            tempoMs = System.currentTimeMillis() - inicioMs;
            for (CasaBotao[] linha : botoes) {
                for (CasaBotao b : linha) b.atualizar();
            }
        }
        final int partida = geracao;
        final Runnable depois = () -> {
            if (!fim) return;
            Timer pausa = new Timer(720, ev -> {
                if (partida == geracao) terminar(venceu);
            });
            pausa.setRepeats(false);
            pausa.start();
        };

        switch (r.getTipo()) {
            case AGUA:
                mensagem("Tiro na água em " + coord + "." + (pontos < 0 ? "  " + pontos + " pts" : ""),
                        BarraStatus.Tipo.AGUA);
                animarTiro(l, c, quadrosAgua, () -> {
                    botoes[l][c].setIcon(iconeAgua);
                    botoes[l][c].marcarResultado(1);
                    depois.run();
                });
                break;
            case ACERTO:
                mensagem("Acertou em " + coord + "!  Embarcação: " + r.getEmbarcacao().getTipo().getNome()
                        + "  +" + pontos + " pts" + sequencia, BarraStatus.Tipo.ACERTO);
                animarTiro(l, c, quadrosExplosao, () -> {
                    botoes[l][c].setIcon(ArteFrota.icone(casa, r.getEmbarcacao(), indice(r.getEmbarcacao(), l, c), 1));
                    botoes[l][c].marcarResultado(2);
                    depois.run();
                });
                break;
            case AFUNDOU:
                mensagem("Acertou em " + coord + " e afundou o " + r.getEmbarcacao().getTipo().getNome()
                        + "!  +" + pontos + " pts" + sequencia, BarraStatus.Tipo.AFUNDOU);
                animarTiro(l, c, quadrosExplosao, () -> {
                    desenharNavio(r.getEmbarcacao(), 2, false);
                    depois.run();
                });
                break;
            default:
                break;
        }
        atualizarPlacar();
    }

    private void animarTiro(final int l, final int c, final ImageIcon[] quadros, final Runnable aoTerminar) {
        final int partida = geracao;
        final int[] atual = {0};
        final long inicioAnimacao=System.nanoTime();
        botoes[l][c].setIcon(quadros[0]);
        final Timer animacao = new Timer(100, null);
        animacao.addActionListener(e -> {
            if (partida != geracao) {     
                animacao.stop();
                return;
            }
            atual[0]++;
            if (atual[0] < quadros.length) {
                botoes[l][c].setIcon(quadros[atual[0]]);
            } else if (System.nanoTime()-inicioAnimacao >= 960_000_000L) {
                animacao.stop();
                animandoTiro = false;
                aoTerminar.run();
                atualizarInteratividade();
            }
        });
        animacao.start();
    }

    private static int indice(Embarcacao e, int l, int c) {
        java.util.List<int[]> pos = e.getPosicoes();
        for (int i = 0; i < pos.size(); i++) {
            if (pos.get(i)[0] == l && pos.get(i)[1] == c) return i;
        }
        return 0;
    }

    private void desenharNavio(Embarcacao e, int estado, boolean soAtingidas) {
        int i = 0;
        for (int[] pos : e.getPosicoes()) {
            if (!soAtingidas || tabuleiro.foiAtingida(pos[0], pos[1])) {
                botoes[pos[0]][pos[1]].setIcon(ArteFrota.icone(casa, e, i, estado));
                botoes[pos[0]][pos[1]].marcarResultado(estado==2?3:2);
                if(estado==2)botoes[pos[0]][pos[1]].destacarAfundamento();
            }
            i++;
        }
    }

    private void atualizarInteratividade() {
        for (CasaBotao[] linha : botoes) for (CasaBotao b : linha) b.atualizar();
        if (btnDica != null) btnDica.setEnabled(!fimDeJogo && !animandoTiro);
    }

    private void pedirDica() {
        if (fimDeJogo || animandoTiro) return;
        if (tabuleiro.getDicasRestantes() <= 0) {
            mensagem("Você já usou todas as dicas desta partida.", BarraStatus.Tipo.ALERTA);
            return;
        }
        if (pontuacao.getPontos() < Pontuacao.CUSTO_DICA) {
            mensagem("A dica custa " + Pontuacao.CUSTO_DICA + " pontos. Você ainda não tem pontos suficientes.",
                    BarraStatus.Tipo.ALERTA);
            return;
        }
        int[] pos = tabuleiro.revelarDica();
        if (pos == null) {
            mensagem("Não há mais dicas disponíveis.", BarraStatus.Tipo.ALERTA);
            return;
        }
        pontuacao.gastarDica();
        botoes[pos[0]][pos[1]].setIcon(iconeDica);
        botoes[pos[0]][pos[1]].marcarResultado(4);
        mensagem("Dica: há uma embarcação em " + coordenada(pos[0], pos[1])
                + ".  -" + Pontuacao.CUSTO_DICA + " pts", BarraStatus.Tipo.ALERTA);
        Sons.dica();
        atualizarPlacar();
    }


    private void atualizarPlacar() {
        int restantes = tabuleiro.getTirosRestantes();
        double fracao = restantes / (double) nivel.getTiros();
        Color cor = BarraProgresso.corMunicao(fracao);
        nTiros.set(String.valueOf(Math.max(0, restantes)), "de " + nivel.getTiros(), cor);
        barraTiros.setMunicao(fracao);
        nPontos.set(String.valueOf(pontuacao.getPontos()), "", Tema.TEXTO);
        lblPartes.setText("Partes atingidas: " + tabuleiro.getPartesAtingidas() + "/" + tabuleiro.getTotalPartes());
        barraCasco.set(tabuleiro.getPartesAtingidas() / (double)tabuleiro.getTotalPartes(), Tema.DESTAQUE);
        for (TipoEmbarcacao tipo : TipoEmbarcacao.values()) {
            linhasFrota.get(tipo).setAfundadas(tabuleiro.contarAfundadas(tipo));
        }
        btnDica.setText("Dica (" + tabuleiro.getDicasRestantes() + ")");
        atualizarInteratividade();
    }

    private void atualizarTempo() {
        if (inicioMs > 0 && !fimDeJogo) tempoMs = System.currentTimeMillis() - inicioMs;
        nTempo.set(formatarTempo(tempoMs), "", Tema.TEXTO);
    }

    private void atualizarRecorde() {
        long[] r = Recordes.get(nivel);
        lblRecorde.setText(r == null
                ? "Recorde: nenhum ainda"
                : "Recorde: " + r[0] + " pts (" + formatarTempo(r[1]) + ")");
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

    private void terminar(boolean venceu) {
        int usados = nivel.getTiros() - tabuleiro.getTirosRestantes();
        String titulo;
        String[] mensagens;
        boolean novoRecorde = false;
        if (venceu) {
            int bonus = pontuacao.bonusVitoria(tabuleiro.getTirosRestantes());
            novoRecorde = Recordes.registrar(nivel, pontuacao.getPontos(), tempoMs);
            Sons.vitoria();
            titulo = "Vitória!";
            mensagens = new String[]{
                "Jogador " + nomeJogador + " afundou toda a frota usando " + usados + " de "
                        + nivel.getTiros() + " tiros.",
                "Bônus pelos tiros que sobraram: +" + bonus + " pts"
            };
        } else {
            for (Embarcacao e : tabuleiro.getFrota()) {
                for (int[] pos : e.getPosicoes()) {
                    if (!tabuleiro.foiAtingida(pos[0], pos[1])) {
                        botoes[pos[0]][pos[1]].setIcon(ArteFrota.icone(casa, e, indice(e, pos[0], pos[1]), 3));
                    }
                }
            }
            Sons.derrota();
            titulo = "Fim de jogo";
            mensagens = new String[]{
                "Jogador " + nomeJogador + " não afundou toda a frota antes de a munição acabar.",
                "As embarcações que faltaram foram reveladas no tabuleiro."
            };
        }

        atualizarPlacar();
        atualizarTempo();
        atualizarRecorde();
        if (venceu) mensagem("Vitória! Toda a frota foi afundada.", BarraStatus.Tipo.VITORIA);
        else mensagem("Fim de jogo: os tiros acabaram.", BarraStatus.Tipo.DERROTA);

        int precisao = usados == 0 ? 0 : (int)Math.round(100.0 * tabuleiro.getPartesAtingidas() / usados);
        String[][] estatisticas = {
            {String.valueOf(pontuacao.getPontos()), "PONTOS"},
            {precisao + "%", "PRECISÃO"},
            {formatarTempo(tempoMs), "TEMPO"}
        };
        int op = DialogoResultado.mostrar(this, venceu, titulo, mensagens, estatisticas,
                novoRecorde ? "Novo recorde neste nível!" : null);
        if (op == DialogoResultado.JOGAR_NOVAMENTE) novoJogo();
        else if (op == DialogoResultado.TROCAR_NIVEL) voltarMenu();
        else if (op == DialogoResultado.SAIR) System.exit(0);
    }
}
