package batalhanaval;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

final class DialogoAjuda extends JDialog {
    private static final long serialVersionUID = 1L;

    private DialogoAjuda(Window dono) {
        super(dono, "Como jogar", ModalityType.APPLICATION_MODAL);
        setIconImages(Icones.imagensDaJanela());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        PainelFundo fundo = new PainelFundo();
        fundo.setLayout(new BorderLayout(0, 14));
        fundo.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        fundo.add(Tema.rotulo("Como jogar", Font.BOLD, 28, Tema.TEXTO), BorderLayout.NORTH);

        Cartao conteudo = new Cartao(18);
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        secao(conteudo, "OBJETIVO",
                "Encontre e afunde todas as embarcações do tabuleiro. Clique em uma casa para atirar: "
                + "o jogo mostra água, acerto (com o nome da embarcação) ou afundou.");
        secao(conteudo, "EMBARCAÇÕES",
                "Submarino: 1 casa · Destroier: 2 · Cruzador: 3 · Encouraçado: 4 · Porta-aviões: 5. "
                + "São sorteadas na horizontal ou na vertical, sem sobreposição.");
        secao(conteudo, "MODO CLÁSSICO",
                "Os tiros são limitados: 30 no Fácil (6x6), 35 no Intermediário (7x7) e 40 no Difícil (8x8). "
                + "Você vence se afundar toda a frota antes de os tiros acabarem.");
        secao(conteudo, "CONTRA O ROBÔ",
                "Cada um atira uma vez por turno, no campo do outro. Vence quem afundar primeiro toda a frota "
                + "adversária. Não há limite de tiros neste modo; a partida segue até uma frota ser afundada. "
                + "A moldura luminosa indica de quem é a vez.");
        secao(conteudo, "PONTUAÇÃO",
                "Acerto: +10. Afundar: +5 por casa da embarcação. Acertos seguidos: +2 a mais a cada acerto (até +10). "
                + "Tiro na água: até -2. Dica: -15 (3 por partida). "
                + "Vitória: +10 por tiro que sobrou. Contra o robô: +100 pela vitória e +5 por casa da sua frota que sobrou.");
        fundo.add(conteudo, BorderLayout.CENTER);

        BotaoEstilizado ok = new BotaoEstilizado("Entendi", Tema.AZUL);
        ok.setPreferredSize(new Dimension(150, 42));
        ok.addActionListener(e -> dispose());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER));
        rodape.setOpaque(false);
        rodape.add(ok);
        fundo.add(rodape, BorderLayout.SOUTH);

        setContentPane(fundo);
        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    private static void secao(JPanel destino, String titulo, String texto) {
        JLabel t = Tema.rotulo(titulo, Font.BOLD, 12, titulo.equals("OBJETIVO")?Tema.AZUL_CLARO:Tema.DESTAQUE);
        JLabel c = Tema.rotulo("<html><body style='width:470px'>" + texto + "</body></html>", Font.PLAIN, 14, Tema.TEXTO);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        destino.add(t);
        destino.add(Box.createVerticalStrut(3));
        destino.add(c);
        destino.add(Box.createVerticalStrut(12));
    }

    static void mostrar(Window dono) {
        new DialogoAjuda(dono).setVisible(true);
    }
}
