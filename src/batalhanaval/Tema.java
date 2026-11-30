package batalhanaval;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JLabel;

final class Tema {
    static final Color FUNDO_TOPO = new Color(0x030B15);
    static final Color FUNDO_BASE = new Color(0x071B2F);
    static final Color FUNDO_ABISMO = new Color(0x081220);
    static final Color ACO = new Color(62, 99, 111);
    static final Color DETALHE = new Color(28, 54, 67);
    static final Color DECK = new Color(42, 72, 82);
    static final Color CARTAO = DETALHE;
    static final Color CARTAO_BORDA = ACO;
    static final Color CARTAO_BRILHO = new Color(0x6EDFFF);
    static final Color CABINE = new Color(0xDCE4F0);
    static final Color TEXTO = CABINE;
    static final Color TEXTO_SUAVE = new Color(0x8FB4C9);
    static final Color DESTAQUE = new Color(0x4FF3D1);
    static final Color AZUL = new Color(0x4AA5FF);
    static final Color VERDE = new Color(0x45E2BF);
    static final Color VERMELHO = new Color(0xFF626B);
    static final Color SAIR = new Color(0xB83E50);
    static final Color AZUL_CLARO = new Color(0x8AD7FF);
    static final Color AMBAR = new Color(0xFFAE5C);
    static final Color AMBAR_CLARO = new Color(0xFFDA9A);
    static final Color LARANJA = AMBAR_CLARO;
    static final Color CASA_BORDA = new Color(0x12314E);
    private static final Font TITULO_NORMAL = carregarFonte("/fonts/Aldrich-Regular.ttf", new Font("Dialog", Font.PLAIN, 12));
    private static final Font TITULO_BOLD = carregarFonte("/fonts/Aldrich-Regular.ttf", new Font("Dialog", Font.BOLD, 12));
    private static final Font CORPO_NORMAL = carregarFonte("/fonts/Rajdhani-Regular.ttf", new Font("SansSerif", Font.PLAIN, 12));
    private static final Font CORPO_MEDIO = carregarFonte("/fonts/Rajdhani-SemiBold.ttf", new Font("SansSerif", Font.BOLD, 12));
    private Tema() { }

    private static Font carregarFonte(String recurso, Font fallback) {
        try (java.io.InputStream in = Tema.class.getResourceAsStream(recurso)) {
            if (in != null) return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception ignorada) { }
        return fallback;
    }
    static Font fonte(int estilo, int tamanho) {
        return (estilo == Font.BOLD ? CORPO_MEDIO : CORPO_NORMAL).deriveFont(estilo, (float)tamanho);
    }
    static Font fonteTitulo(int estilo, int tamanho) {
        return (estilo == Font.BOLD ? TITULO_BOLD : TITULO_NORMAL).deriveFont(estilo, (float)tamanho);
    }
    static JLabel rotulo(String texto, int estilo, int tamanho, Color cor) {
        JLabel r = new JLabel(texto);
        r.setFont(estilo == Font.BOLD && tamanho >= 16 ? fonteTitulo(estilo, tamanho) : fonte(estilo, tamanho));
        r.setForeground(cor);
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        return r;
    }
    static void suave(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }
    static Rectangle areaUtil() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    }
    static int casaQueCabe(int n, int alturaFixa, int larguraFixa, int tabuleirosLadoALado, int minimo, int maximo) {
        Rectangle a = areaUtil();
        int porAltura = (a.height - 60 - alturaFixa) / n - 2;
        int porLargura = (a.width - larguraFixa) / (tabuleirosLadoALado * n) - 2;
        return Math.max(minimo, Math.min(maximo, Math.min(porAltura, porLargura)));
    }
    static Color translucido(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }
}
