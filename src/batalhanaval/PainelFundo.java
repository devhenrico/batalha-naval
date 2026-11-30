package batalhanaval;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.JPanel;
import javax.swing.Timer;

final class PainelFundo extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Timer animacao;
    private long inicio = System.nanoTime();
    PainelFundo() {
        setOpaque(true);
        animacao = new Timer(60, e -> { if (isShowing()) repaint(); });
    }
    @Override public void addNotify() { super.addNotify(); inicio = System.nanoTime(); animacao.start(); }
    @Override public void removeNotify() { animacao.stop(); super.removeNotify(); }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D p = (Graphics2D) g.create();
        Tema.suave(p);
        int w = getWidth(), h = getHeight();
        double t = (System.nanoTime() - inicio) / 1e9;

        p.setPaint(new GradientPaint(0, 0, Tema.FUNDO_ABISMO, 0, h, Tema.FUNDO_BASE));
        p.fillRect(0, 0, w, h);

        p.setPaint(new RadialGradientPaint(new Point2D.Double(w * .78, h * .36), Math.max(w, h) * .52f,
                new float[]{0f, .35f, 1f},
                new Color[]{new Color(64, 145, 255, 58), new Color(14, 60, 121, 18), new Color(0, 0, 0, 0)}));
        p.fillRect(0, 0, w, h);
        p.setPaint(new RadialGradientPaint(new Point2D.Double(w * .20, h * .80), Math.max(w, h) * .40f,
                new float[]{0f, .45f, 1f},
                new Color[]{new Color(50, 225, 205, 32), new Color(8, 44, 74, 10), new Color(0, 0, 0, 0)}));
        p.fillRect(0, 0, w, h);

        p.setStroke(new BasicStroke(1f));
        for (int x = 16; x < w; x += 40) {
            p.setColor(new Color(120, 194, 255, x % 200 == 16 ? 24 : 10));
            p.drawLine(x, 0, x, h);
        }
        for (int y = 16; y < h; y += 40) {
            p.setColor(new Color(120, 194, 255, y % 200 == 16 ? 22 : 10));
            p.drawLine(0, y, w, y);
        }

        p.setStroke(new BasicStroke(1f));
        for (int k = 0; k < 8; k++) {
            Path2D fluxo = new Path2D.Double();
            double yy = 70 + k * 65 + Math.sin(t * .55 + k) * 8;
            fluxo.moveTo(-20, yy);
            for (int x = -20; x <= w + 40; x += 28) {
                double dy = Math.sin(x * .008 + k * .85 + t * .6) * 7;
                fluxo.lineTo(x, yy + dy);
            }
            p.setColor(new Color(82, 179, 244, 18));
            p.draw(fluxo);
        }

        double cx = w * .88, cy = h * .53;
        int raio = (int)(Math.min(w, h) * .46);
        p.setColor(new Color(77, 170, 240, 24));
        p.setStroke(new BasicStroke(1.1f));
        for (int r = 100; r <= raio + 40; r += 90) {
            p.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        }
        double ang = t * .42;
        p.setColor(new Color(73, 243, 208, 20));
        p.fill(new Arc2D.Double(cx - raio, cy - raio, raio * 2, raio * 2, -Math.toDegrees(ang), 26, Arc2D.PIE));
        p.setColor(new Color(83, 247, 219, 62));
        p.draw(new Line2D.Double(cx, cy, cx + Math.cos(ang) * raio, cy + Math.sin(ang) * raio));

        p.dispose();
    }
}
