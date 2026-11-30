package batalhanaval;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

final class PainelGrade {
    static final int ALTURA_LETRAS = 22;
    static final int LARGURA_NUMEROS = 26;
    static final int ESPACO = 3;

    private static final Color COR_ROTULO = Tema.TEXTO_SUAVE;

    private PainelGrade() { }

    static JPanel montar(JComponent[][] casas, int tamanhoFonte) {
        int n = casas.length;
        JPanel painel = new JPanel(new BorderLayout(ESPACO, ESPACO));
        painel.setOpaque(false);

        JPanel letras = new JPanel(new GridLayout(1, n, ESPACO, 0));
        letras.setOpaque(false);
        for (int c = 0; c < n; c++) letras.add(rotulo(String.valueOf((char) ('A' + c)), tamanhoFonte));
        JPanel topo = new JPanel(new BorderLayout(ESPACO, 0));
        topo.setOpaque(false);
        topo.add(Box.createRigidArea(new Dimension(LARGURA_NUMEROS, ALTURA_LETRAS)), BorderLayout.WEST);
        topo.add(letras, BorderLayout.CENTER);

        JPanel numeros = new JPanel(new GridLayout(n, 1, 0, ESPACO));
        numeros.setOpaque(false);
        numeros.setPreferredSize(new Dimension(LARGURA_NUMEROS, 0));
        for (int l = 0; l < n; l++) numeros.add(rotulo(String.valueOf(l + 1), tamanhoFonte));

        JPanel centro = new JPanel(new GridLayout(n, n, ESPACO, ESPACO));
        centro.setOpaque(false);
        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) centro.add(casas[l][c]);
        }

        painel.add(topo, BorderLayout.NORTH);
        painel.add(numeros, BorderLayout.WEST);
        painel.add(centro, BorderLayout.CENTER);
        return painel;
    }

    private static JLabel rotulo(String texto, int tamanhoFonte) {
        JLabel r = new JLabel(texto, SwingConstants.CENTER);
        r.setFont(Tema.fonte(Font.PLAIN, tamanhoFonte));
        r.setForeground(COR_ROTULO);
        return r;
    }
}
