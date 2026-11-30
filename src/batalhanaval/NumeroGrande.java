package batalhanaval;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

final class NumeroGrande extends JComponent {
    private static final long serialVersionUID = 1L;
    static final int ESQUERDA = 0;
    static final int CENTRO = 1;
    static final int DIREITA = 2;

    private final Font fonteValor;
    private final Font fonteSufixo;
    private final int alinhamento;
    private String valor = "0";
    private String sufixo = "";
    private Color cor = Tema.TEXTO;

    NumeroGrande(int tamanho, int alinhamento) {
        this.fonteValor = Tema.fonte(Font.PLAIN, tamanho);
        this.fonteSufixo = Tema.fonte(Font.PLAIN, Math.max(12, tamanho / 2));
        this.alinhamento = alinhamento;
        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);
    }

    void set(String valor, String sufixo, Color cor) {
        this.valor = valor;
        this.sufixo = sufixo;
        this.cor = cor;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fv = getFontMetrics(fonteValor);
        FontMetrics fs = getFontMetrics(fonteSufixo);
        int largura = Math.max(fv.stringWidth("8888"), fv.stringWidth(valor)) + (sufixo.isEmpty() ? 0 : 8 + fs.stringWidth(sufixo));
        return new Dimension(largura, fv.getHeight());
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suave(g2);
        FontMetrics fv = g2.getFontMetrics(fonteValor);
        FontMetrics fs = g2.getFontMetrics(fonteSufixo);
        int largura = fv.stringWidth(valor) + (sufixo.isEmpty() ? 0 : 8 + fs.stringWidth(sufixo));
        int x = alinhamento == ESQUERDA ? 0 : alinhamento == CENTRO ? (getWidth() - largura) / 2 : getWidth() - largura;
        int linhaBase = fv.getAscent() + (getHeight() - fv.getHeight()) / 2;
        g2.setFont(fonteValor);
        g2.setColor(cor);
        g2.drawString(valor, x, linhaBase);
        if (!sufixo.isEmpty()) {
            g2.setFont(fonteSufixo);
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.drawString(sufixo, x + fv.stringWidth(valor) + 8, linhaBase);
        }
        g2.dispose();
    }
}
