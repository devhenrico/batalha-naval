package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

final class BarraStatus extends JPanel {
    private static final long serialVersionUID = 1L;
    enum Tipo {
        INFO(new Color(0x4F8CFF)), AGUA(new Color(0x6C8DB8)), ACERTO(new Color(0xF2A33A)), AFUNDOU(new Color(0xE5534B)),
        ALERTA(new Color(0xE8C468)), VITORIA(new Color(0x3FB27F)), DERROTA(new Color(0xE5534B));
        final Color cor; Tipo(Color cor) { this.cor = cor; }
    }
    private final JLabel texto = new JLabel(" ") {
        private static final long serialVersionUID = 1L;
        @Override public JToolTip createToolTip() {
            return new DicaEstilizada(this);
        }
    };
    private Color faixa = corLegivel(Tipo.INFO);

    private static Color corLegivel(Tipo tipo) {
        switch (tipo) {
            case INFO: return new Color(0x8BCBFF);      
            case ALERTA: return new Color(0xF4CB79);    
            case AGUA: return new Color(0xA8CDDF);
            case ACERTO: return new Color(0xFFC281);
            case AFUNDOU: return new Color(0xFF9992);
            case VITORIA: return new Color(0x69E5B6);
            case DERROTA: return new Color(0xFF9992);
            default: return Tema.TEXTO;
        }
    }

    private static String escaparHtml(String valor) {
        return valor.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String hex(Color cor) {
        return String.format("#%02X%02X%02X", cor.getRed(), cor.getGreen(), cor.getBlue());
    }

    BarraStatus() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(11, 38, 11, 16));
        texto.setFont(Tema.fonte(Font.PLAIN, 15));
        texto.setForeground(Tema.TEXTO);
        texto.setVerticalAlignment(SwingConstants.CENTER);
        add(texto, BorderLayout.CENTER);
    }
    private static String tituloPara(Tipo tipo) {
        switch (tipo) {
            case INFO: return "COMANDO PRONTO";
            case AGUA: return "TIRO NA ÁGUA";
            case ACERTO: return "ALVO ATINGIDO";
            case AFUNDOU: return "NAVIO AFUNDADO";
            case ALERTA: return "ALERTA";
            case VITORIA: return "VITÓRIA";
            case DERROTA: return "DERROTA";
            default: return "STATUS";
        }
    }
    void mostrar(String mensagem, Tipo tipo) {
        faixa = corLegivel(tipo);
        String titulo = tituloPara(tipo);
        String descricao = mensagem;
        int separador = mensagem.indexOf('•');
        if (separador > 0) {
            String possivelTitulo = mensagem.substring(0, separador).trim();
            if (!possivelTitulo.isEmpty() && possivelTitulo.length() <= 28
                    && possivelTitulo.equals(possivelTitulo.toUpperCase(java.util.Locale.ROOT))) {
                titulo = possivelTitulo;
                descricao = mensagem.substring(separador + 1).trim();
            }
        }
        if (tipo == Tipo.VITORIA && descricao.startsWith("Vitória! ")) {
            descricao = descricao.substring("Vitória! ".length());
        } else if (tipo == Tipo.DERROTA && descricao.startsWith("Derrota: ")) {
            descricao = descricao.substring("Derrota: ".length());
        }
        texto.setText("<html><span style='font-family:" + Tema.fonteTitulo(Font.BOLD, 14).getFamily() + ";font-weight:bold;color:" + hex(faixa) + ";'>"
                + escaparHtml(titulo) + "</span>"
                + "<span style='color:" + hex(Tema.TEXTO) + ";'>&nbsp; • &nbsp;"
                + escaparHtml(descricao) + "</span></html>");
        texto.setToolTipText(mensagem);
        repaint();
    }
    @Override public Dimension getPreferredSize() { Dimension d = super.getPreferredSize(); return new Dimension(d.width, Math.max(d.height, 48)); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create(); Tema.suave(g2);
        int w = getWidth(), h = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 12, 12);
        g2.setPaint(new GradientPaint(0,0,new Color(12,39,63,235),0,h,new Color(9,28,47,246)));
        g2.fill(forma);
        g2.setColor(Tema.CARTAO_BORDA); g2.draw(forma);
        g2.setColor(new Color(faixa.getRed(), faixa.getGreen(), faixa.getBlue(), 40));
        g2.fill(new Ellipse2D.Double(12, (h - 22) / 2.0 + 1, 22, 22));
        g2.setColor(faixa); g2.fill(new Ellipse2D.Double(19, (h - 8) / 2.0 + 1, 8, 8));
        g2.setColor(new Color(100,180,245,40)); g2.drawLine(42, 8, w - 10, 8);
        g2.dispose();
    }
}
