package chronoshift.entities;

import chronoshift.core.Camera;

import java.awt.*;

import static chronoshift.core.GameConstants.*;

public class Orb {

    public final int x, y;
    private int frame = 0;

    private static final Color ORB_COLOR = new Color(0x1D9E75);

    public Orb(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void tick() { frame++; }

    public void render(Graphics2D g2, Camera cam) {
        if (!cam.inView(x, y)) return;
        int sx = cam.toScreenX(x);
        int sy = cam.toScreenY(y);
        int cx = sx + CELL / 2;
        int cy = sy + CELL / 2;

        float pulse = 0.7f + 0.3f * (float) Math.sin(frame * 0.14 + x);

        // Glow ring
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f));
        g2.setColor(ORB_COLOR);
        int gr = (int)(9 * pulse);
        g2.fillOval(cx - gr, cy - gr, gr * 2, gr * 2);

        // Core
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
        g2.fillOval(cx - 5, cy - 5, 10, 10);
        g2.setComposite(old);
    }
}
