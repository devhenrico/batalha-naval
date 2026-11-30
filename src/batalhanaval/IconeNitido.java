package batalhanaval;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;

final class IconeNitido extends ImageIcon {
    private static final long serialVersionUID = 1L;
    private final int lado;

    IconeNitido(Image imagem, int lado) {
        super(imagem);
        this.lado = lado;
    }

    @Override
    public int getIconWidth() { return lado; }

    @Override
    public int getIconHeight() { return lado; }

    @Override
    public synchronized void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(getImage(), x, y, lado, lado, c);
        g2.dispose();
    }
}
