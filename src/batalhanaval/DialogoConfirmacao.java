package batalhanaval;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

final class DialogoConfirmacao extends JDialog {
    private static final long serialVersionUID = 1L;
    private boolean confirmada;

    private DialogoConfirmacao(JFrame dono, String titulo, String mensagem) {
        super(dono, titulo, true);
        setIconImages(Icones.imagensDaJanela());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        PainelFundo fundo = new PainelFundo();
        fundo.setLayout(new BorderLayout(0, 14));
        fundo.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        fundo.add(criarTopo(titulo), BorderLayout.NORTH);
        fundo.add(criarMensagem(mensagem), BorderLayout.CENTER);

        BotaoEstilizado nao = BotaoEstilizado.contorno("Não");
        nao.setPreferredSize(new Dimension(112, 40));
        nao.addActionListener(e -> dispose());
        BotaoEstilizado sim = new BotaoEstilizado("Sim", Tema.SAIR);
        sim.setPreferredSize(new Dimension(112, 40));
        sim.addActionListener(e -> {
            confirmada = true;
            dispose();
        });

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        acoes.setOpaque(false);
        acoes.add(sim);
        acoes.add(nao);
        fundo.add(acoes, BorderLayout.SOUTH);

        setContentPane(fundo);
        getRootPane().setDefaultButton(sim);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    static boolean mostrar(JFrame dono, String titulo, String mensagem) {
        DialogoConfirmacao dialogo = new DialogoConfirmacao(dono, titulo, mensagem);
        dialogo.setVisible(true);
        return dialogo.confirmada;
    }

    private JComponent criarTopo(String titulo) {
        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(new JLabel(Icones.logo(34, Tema.AMBAR)), BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Tema.rotulo("CONFIRMAÇÃO DE OPERAÇÃO", Font.BOLD, 11, Tema.AMBAR));
        textos.add(Box.createVerticalStrut(3));
        JLabel chamada = Tema.rotulo(titulo, Font.BOLD, 22, Tema.TEXTO);
        chamada.setFont(Tema.fonteTitulo(Font.BOLD, 22));
        textos.add(chamada);
        topo.add(textos, BorderLayout.CENTER);
        return topo;
    }

    private JComponent criarMensagem(String mensagem) {
        Cartao cartao = new Cartao(16);
        cartao.setLayout(new BorderLayout());
        JLabel texto = new JLabel(mensagem);
        texto.setFont(Tema.fonte(Font.PLAIN, 16));
        texto.setForeground(Tema.TEXTO);
        cartao.add(texto, BorderLayout.CENTER);
        return cartao;
    }
}
