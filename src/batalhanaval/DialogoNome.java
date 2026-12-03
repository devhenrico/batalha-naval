package batalhanaval;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

final class DialogoNome extends JDialog {
    private static final long serialVersionUID = 1L;
    private final JTextField campoNome = new CampoArredondado(24);
    private final JLabel feedback = Tema.rotulo(
            "Este nome aparecerá na partida e no resultado.", Font.PLAIN, 13, Tema.TEXTO_SUAVE);
    private String nome;

    private DialogoNome(JFrame dono) {
        super(dono, "Identificação do jogador", true);
        setIconImages(Icones.imagensDaJanela());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        PainelFundo fundo = new PainelFundo();
        fundo.setLayout(new BorderLayout(0, 14));
        fundo.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        fundo.add(criarTopo(), BorderLayout.NORTH);
        fundo.add(criarFormulario(), BorderLayout.CENTER);

        BotaoEstilizado cancelar = BotaoEstilizado.contorno("Cancelar");
        cancelar.setPreferredSize(new Dimension(112, 40));
        cancelar.addActionListener(e -> dispose());
        BotaoEstilizado confirmar = new BotaoEstilizado("Confirmar", Tema.AZUL);
        confirmar.setPreferredSize(new Dimension(126, 40));
        confirmar.addActionListener(e -> confirmar());

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        acoes.add(cancelar);
        acoes.add(confirmar);
        fundo.add(acoes, BorderLayout.SOUTH);

        setContentPane(fundo);
        getRootPane().setDefaultButton(confirmar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    static String mostrar(JFrame dono) {
        DialogoNome dialogo = new DialogoNome(dono);
        SwingUtilities.invokeLater(() -> dialogo.campoNome.requestFocusInWindow());
        dialogo.setVisible(true);
        return dialogo.nome;
    }

    private JComponent criarTopo() {
        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(new JLabel(Icones.logo(34, Tema.DESTAQUE)), BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel etiqueta = Tema.rotulo("IDENTIFICAÇÃO DO JOGADOR", Font.BOLD, 11, Tema.DESTAQUE);
        JLabel titulo = Tema.rotulo("Como devemos chamar você?", Font.BOLD, 22, Tema.TEXTO);
        titulo.setFont(Tema.fonteTitulo(Font.BOLD, 22));
        textos.add(etiqueta);
        textos.add(Box.createVerticalStrut(3));
        textos.add(titulo);
        topo.add(textos, BorderLayout.CENTER);
        return topo;
    }

    private JComponent criarFormulario() {
        Cartao cartao = new Cartao(16);
        cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
        JLabel rotulo = Tema.rotulo("NOME DO COMANDANTE", Font.BOLD, 12, Tema.AZUL_CLARO);
        rotulo.setAlignmentX(LEFT_ALIGNMENT);
        cartao.add(rotulo);
        cartao.add(Box.createVerticalStrut(8));

        campoNome.setFont(Tema.fonte(Font.PLAIN, 16));
        campoNome.setForeground(Tema.TEXTO);
        campoNome.setCaretColor(Tema.DESTAQUE);
        campoNome.setSelectionColor(new Color(0x246C83));
        campoNome.setBackground(new Color(0x081A2B));
        campoNome.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        campoNome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        campoNome.setAlignmentX(LEFT_ALIGNMENT);
        campoNome.addActionListener(e -> confirmar());
        cartao.add(campoNome);
        cartao.add(Box.createVerticalStrut(8));

        feedback.setHorizontalAlignment(SwingConstants.LEFT);
        feedback.setAlignmentX(LEFT_ALIGNMENT);
        cartao.add(feedback);
        return cartao;
    }

    private void confirmar() {
        String valor = campoNome.getText().trim();
        if (valor.isEmpty()) {
            feedback.setText("Digite um nome para iniciar a partida.");
            feedback.setForeground(Tema.AMBAR);
            campoNome.requestFocusInWindow();
            return;
        }
        nome = valor;
        dispose();
    }

    private static final class CampoArredondado extends JTextField {
        private static final long serialVersionUID = 1L;

        CampoArredondado(int colunas) {
            super(colunas);
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D)g.create();
            Tema.suave(p);
            RoundRectangle2D forma = new RoundRectangle2D.Double(
                    .5, .5, getWidth() - 1, getHeight() - 1, 12, 12);
            p.setColor(getBackground());
            p.fill(forma);
            p.setColor(new Color(0x4A829F));
            p.draw(forma);
            p.dispose();
            super.paintComponent(g);
        }
    }
}
