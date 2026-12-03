package batalhanaval;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

final class DialogoPosicionamento extends JDialog {
    private static final long serialVersionUID = 1L;
    private final Nivel nivel;
    private final int n;
    private final int casa;
    private final JLabel[][] celulas;
    private final JLabel lblAtual = Tema.rotulo(" ", Font.BOLD, 14, Tema.DESTAQUE);
    private final JLabel lblOrientacao = Tema.rotulo(" ", Font.PLAIN, 12, Tema.TEXTO_SUAVE);
    private final List<Embarcacao> embarcacoes = new ArrayList<Embarcacao>();
    private final List<TipoEmbarcacao> fila = new ArrayList<TipoEmbarcacao>();
    private final int[][] grade;
    private boolean vertical;
    private int hoverLinha = -1, hoverColuna = -1;
    private final JLabel lblFeedback = Tema.rotulo("Clique na primeira casa do navio.", Font.PLAIN, 12, Tema.TEXTO_SUAVE);
    private Tabuleiro resultado;
    private BotaoEstilizado btnConfirmar;

    private DialogoPosicionamento(JFrame dono, Nivel nivel, int casa) {
        super(dono, "Posicionar frota", true);
        this.nivel = nivel;
        this.casa = Math.max(28, Math.min(43, casa));
        this.n = nivel.getTamanho();
        this.celulas = new JLabel[n][n];
        this.grade = new int[n][n];
        setIconImages(Icones.imagensDaJanela());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().registerKeyboardAction(e -> { vertical = !vertical; atualizarEstado(); },
            KeyStroke.getKeyStroke('R'), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> dispose(),
            KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        montarFila();

        PainelFundo raiz = new PainelFundo();
        raiz.setLayout(new BorderLayout(0, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        raiz.add(criarTopo(), BorderLayout.NORTH);
        raiz.add(criarCentro(), BorderLayout.CENTER);
        raiz.add(criarAcoes(), BorderLayout.SOUTH);
        setContentPane(raiz);
        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
        atualizarEstado();
    }

    static Tabuleiro mostrar(JFrame dono, Nivel nivel, int casa) {
        DialogoPosicionamento d = new DialogoPosicionamento(dono, nivel, casa);
        d.setVisible(true);
        return d.resultado;
    }

    private void montarFila() {
        TipoEmbarcacao[] tipos = TipoEmbarcacao.values();
        for (int i = tipos.length - 1; i >= 0; i--) {
            for (int q = 0; q < nivel.getQuantidade(tipos[i]); q++) fila.add(tipos[i]);
        }
    }

    private JComponent criarTopo() {
        JPanel topo = new JPanel();
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        JLabel tit = Tema.rotulo("POSICIONE SUA FROTA", Font.BOLD, 22, Tema.TEXTO);
        tit.setFont(Tema.fonteTitulo(Font.BOLD, 22));
        topo.add(tit);
        topo.add(Box.createVerticalStrut(5));
        topo.add(Tema.rotulo("Antes do duelo, escolha onde cada embarcação ficará. Você pode alternar entre horizontal e vertical.", Font.PLAIN, 12, Tema.TEXTO_SUAVE));
        topo.add(Box.createVerticalStrut(8));
        topo.add(lblAtual);
        topo.add(Box.createVerticalStrut(2));
        topo.add(lblOrientacao);
        topo.add(Box.createVerticalStrut(3));
        topo.add(lblFeedback);
        return topo;
    }

    private JComponent criarCentro() {
        JPanel centro = new JPanel(new BorderLayout(12, 0));
        centro.setOpaque(false);
        MolduraSetor moldura = new MolduraSetor(n, true);
        moldura.add(criarGrade());
        centro.add(moldura, BorderLayout.CENTER);

        Cartao legenda = new Cartao(12);
        legenda.setLayout(new BoxLayout(legenda, BoxLayout.Y_AXIS));
        legenda.add(Tema.rotulo("FROTA", Font.BOLD, 14, Tema.AZUL_CLARO));
        legenda.add(Box.createVerticalStrut(4));
        for (TipoEmbarcacao t : TipoEmbarcacao.values()) {
            legenda.add(Tema.rotulo(t.getNome() + "  ·  " + t.getTamanho() + " casas  ·  " + nivel.getQuantidade(t) + "x", Font.PLAIN, 12, Tema.TEXTO_SUAVE));
            legenda.add(Box.createVerticalStrut(2));
        }
        legenda.add(Box.createVerticalStrut(8));
        legenda.add(Tema.rotulo("Clique no tabuleiro para posicionar.", Font.PLAIN, 12, Tema.TEXTO));
        legenda.add(Tema.rotulo("R ou Girar: alternar orientação.", Font.PLAIN, 12, Tema.TEXTO));
        centro.add(legenda, BorderLayout.EAST);
        return centro;
    }

    private JPanel criarGrade() {
        JPanel grid = new JPanel(new BorderLayout(3,3));
        grid.setOpaque(false);
        JPanel letras = new JPanel(new GridLayout(1,n,3,0)); letras.setOpaque(false);
        for (int c=0;c<n;c++) letras.add(rotulo(String.valueOf((char)('A'+c))));
        JPanel topo = new JPanel(new BorderLayout(3,0)); topo.setOpaque(false);
        topo.add(Box.createRigidArea(new Dimension(26,22)), BorderLayout.WEST);
        topo.add(letras, BorderLayout.CENTER);
        JPanel nums = new JPanel(new GridLayout(n,1,0,3)); nums.setOpaque(false); nums.setPreferredSize(new Dimension(26,0));
        for (int l=0;l<n;l++) nums.add(rotulo(String.valueOf(l+1)));
        JPanel casas = new JPanel(new GridLayout(n,n,3,3)); casas.setOpaque(false);
        for (int l=0;l<n;l++) {
            for (int c=0;c<n;c++) {
                final int linha=l, coluna=c;
                JLabel cel = new JLabel("", SwingConstants.CENTER) {
                    protected void paintComponent(Graphics g) {
                        Graphics2D p=(Graphics2D)g.create(); Tema.suave(p);
                        int w=getWidth(), h=getHeight();
                        p.setPaint(new GradientPaint(0,0,new Color(29,88,128,140),0,h,new Color(18,58,91,150)));
                        p.fillRoundRect(0,0,w-1,h-1,8,8);
                        p.setColor(new Color(104,179,225,95));
                        p.drawRoundRect(0,0,w-1,h-1,8,8);
                        if (grade[linha][coluna] > 0) {
                            Color cor = corTipo(TipoEmbarcacao.values()[grade[linha][coluna]-1]);
                            p.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 110));
                            p.fillRoundRect(2,2,w-5,h-5,6,6);
                            p.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 210));
                            p.drawRoundRect(2,2,w-5,h-5,6,6);
                        }
                        if (hoverLinha >= 0 && !fila.isEmpty() && naPrevia(linha, coluna)) {
                            boolean valida = cabe(hoverLinha, hoverColuna, fila.get(0).getTamanho(), vertical);
                            Color brilho = valida ? Tema.DESTAQUE : Tema.VERMELHO;
                            p.setColor(new Color(brilho.getRed(), brilho.getGreen(), brilho.getBlue(), valida ? 100 : 125));
                            p.fillRoundRect(2,2,w-5,h-5,6,6);
                            p.setColor(brilho);
                            p.setStroke(new BasicStroke(1.5f));
                            p.drawRoundRect(2,2,w-5,h-5,6,6);
                        }
                        p.dispose();
                        super.paintComponent(g);
                    }
                };
                cel.setOpaque(false);
                cel.setPreferredSize(new Dimension(casa, casa));
                cel.setFont(Tema.fonte(Font.BOLD, 10));
                cel.setForeground(Tema.TEXTO_SUAVE);
                cel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                cel.addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hoverLinha = linha; hoverColuna = coluna; repintarPrevia(); }
                    public void mouseExited(MouseEvent e) { hoverLinha = -1; hoverColuna = -1; repintarPrevia(); }
                    public void mouseClicked(MouseEvent e) { colocarAtual(linha, coluna); }
                });
                celulas[l][c] = cel;
                casas.add(cel);
            }
        }
        grid.add(topo, BorderLayout.NORTH);
        grid.add(nums, BorderLayout.WEST);
        grid.add(casas, BorderLayout.CENTER);
        return grid;
    }

    private JLabel rotulo(String t) {
        JLabel r = new JLabel(t, SwingConstants.CENTER);
        r.setForeground(Tema.TEXTO_SUAVE);
        r.setFont(Tema.fonte(Font.PLAIN, 12));
        return r;
    }

    private JComponent criarAcoes() {
        JPanel acoes = new JPanel(new GridLayout(1, 5, 10, 0));
        acoes.setOpaque(false);
        BotaoEstilizado girar = new BotaoEstilizado("Girar", new Color(0x1E5F8D));
        girar.addActionListener(e -> { vertical = !vertical; atualizarEstado(); });
        BotaoEstilizado limpar = new BotaoEstilizado("Limpar", new Color(0x546577));
        limpar.addActionListener(e -> limpar());
        BotaoEstilizado auto = new BotaoEstilizado("Automático", new Color(0x17726F));
        auto.addActionListener(e -> preencherAutomatico());
        BotaoEstilizado cancelar = new BotaoEstilizado("Voltar", Tema.SAIR);
        cancelar.addActionListener(e -> dispose());
        btnConfirmar = new BotaoEstilizado("Iniciar duelo", Tema.AZUL);
        btnConfirmar.setEnabled(false);
        btnConfirmar.addActionListener(e -> confirmar());
        acoes.add(girar); acoes.add(limpar); acoes.add(auto); acoes.add(cancelar); acoes.add(btnConfirmar);
        return acoes;
    }

    private void colocarAtual(int linha, int coluna) {
        if (fila.isEmpty()) return;
        TipoEmbarcacao tipo = fila.get(0);
        int t = tipo.getTamanho();
        if (!cabe(linha, coluna, t, vertical)) {
            lblFeedback.setForeground(Tema.VERMELHO);
            lblFeedback.setText("Posição inválida. Gire ou escolha outra casa.");
            Toolkit.getDefaultToolkit().beep();
            return;
        }
        Embarcacao e = new Embarcacao(tipo);
        e.setVertical(vertical);
        for (int i=0;i<t;i++) {
            int l = linha + (vertical ? i : 0);
            int c = coluna + (vertical ? 0 : i);
            grade[l][c] = tipo.ordinal()+1;
            e.adicionarPosicao(l, c);
        }
        embarcacoes.add(e);
        fila.remove(0);
        lblFeedback.setForeground(Tema.DESTAQUE);
        lblFeedback.setText("Embarcação posicionada. Continue a montagem da frota.");
        repintarGrade();
        atualizarEstado();
    }

    private boolean naPrevia(int linha, int coluna) {
        if (fila.isEmpty() || hoverLinha < 0) return false;
        int t = fila.get(0).getTamanho();
        for (int i=0;i<t;i++) {
            int l=hoverLinha+(vertical?i:0), c=hoverColuna+(vertical?0:i);
            if (l==linha && c==coluna) return true;
        }
        return false;
    }

    private boolean cabe(int linha, int coluna, int t, boolean vertical) {
        if (vertical && linha + t > n) return false;
        if (!vertical && coluna + t > n) return false;
        for (int i=0;i<t;i++) {
            int l = linha + (vertical ? i : 0);
            int c = coluna + (vertical ? 0 : i);
            if (grade[l][c] != 0) return false;
        }
        return true;
    }

    private void limpar() {
        for (int l=0;l<n;l++) for (int c=0;c<n;c++) grade[l][c] = 0;
        embarcacoes.clear();
        fila.clear();
        montarFila();
        lblFeedback.setText("Frota reiniciada. Escolha uma casa no tabuleiro.");
        lblFeedback.setForeground(Tema.TEXTO_SUAVE);
        repintarGrade();
        atualizarEstado();
    }

    private void preencherAutomatico() {
        Tabuleiro t = new Tabuleiro(nivel);
        for (int l=0;l<n;l++) for (int c=0;c<n;c++) grade[l][c] = 0;
        embarcacoes.clear();
        for (Embarcacao e : Tabuleiro.copiarFrota(t.getFrota())) {
            embarcacoes.add(e);
            for (int[] pos : e.getPosicoes()) grade[pos[0]][pos[1]] = e.getTipo().ordinal()+1;
        }
        fila.clear();
        lblFeedback.setText("Frota distribuída aleatoriamente. Você pode iniciar o duelo.");
        lblFeedback.setForeground(Tema.DESTAQUE);
        repintarGrade();
        atualizarEstado();
    }

    private void confirmar() {
        if (!fila.isEmpty()) return;
        resultado = new Tabuleiro(nivel, Tabuleiro.copiarFrota(embarcacoes), true);
        dispose();
    }

    private void atualizarEstado() {
        if (fila.isEmpty()) {
            lblAtual.setText("FROTA PRONTA  ·  " + embarcacoes.size() + " NAVIOS");
            lblOrientacao.setText("Revise a posição e clique em Iniciar duelo.");
            btnConfirmar.setEnabled(true);
        } else {
            TipoEmbarcacao atual = fila.get(0);
            lblAtual.setText("NAVIO " + (embarcacoes.size()+1) + "/" + nivel.getTotalEmbarcacoes() + "  ·  " + atual.getNome().toUpperCase() + "  ·  " + atual.getTamanho() + " CASA" + (atual.getTamanho() > 1 ? "S" : ""));
            lblOrientacao.setText("Orientação: " + (vertical ? "Vertical" : "Horizontal") + "   ·   Girar (R)  /  Esc para voltar");
            btnConfirmar.setEnabled(false);
        }
    }

    private void repintarPrevia() {
        for (int l=0;l<n;l++) for (int c=0;c<n;c++) celulas[l][c].repaint();
    }

    private void repintarGrade() {
        for (int l=0;l<n;l++) for (int c=0;c<n;c++) celulas[l][c].setIcon(null);
        for (Embarcacao navio : embarcacoes) {
            List<int[]> posicoes = navio.getPosicoes();
            for (int i=0;i<posicoes.size();i++) {
                int[] pos = posicoes.get(i);
                celulas[pos[0]][pos[1]].setIcon(ArteFrota.icone(casa, navio, i, 0));
            }
        }
        for (int l=0;l<n;l++) for (int c=0;c<n;c++) celulas[l][c].repaint();
    }

    private static Color corTipo(TipoEmbarcacao tipo) {
        switch (tipo) {
            case SUBMARINO: return new Color(0x5EE3CF);
            case DESTROIER: return new Color(0x7AB7FF);
            case CRUZADOR: return new Color(0xFFC571);
            case ENCOURACADO: return new Color(0xFF9C7A);
            case PORTA_AVIOES: return new Color(0xFF7473);
            default: return Tema.AZUL_CLARO;
        }
    }
}
