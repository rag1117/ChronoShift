package chronoshift.entities;

import chronoshift.core.Camera;

import java.awt.*;

import static chronoshift.core.GameConstants.*;

public class DangerZone {

    public final int x, y;

    private static final Color FILL   = new Color(0xE24B4A);
    private static final Color BORDER = new Color(0xE24B4A55);

    public DangerZone(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void render(Graphics2D g2, Camera cam) {
        if (!cam.inView(x, y)) return;
        int sx = cam.toScreenX(x);
        int sy = cam.toScreenY(y);

        Composite old = g2.getComposite();

        // Tinted background
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f));
        g2.setColor(FILL);
        g2.fillRoundRect(sx + 1, sy + 1, CELL - 2, CELL - 2, 4, 4);

        // Border
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        g2.setColor(BORDER);
        g2.setStroke(new BasicStroke(0.5f));
        g2.drawRoundRect(sx + 1, sy + 1, CELL - 2, CELL - 2, 4, 4);

        // X symbol
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
        g2.setColor(FILL);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        String s = "\u2715";
        g2.drawString(s, sx + (CELL - fm.stringWidth(s)) / 2,
            sy + (CELL + fm.getAscent() - fm.getDescent()) / 2);

        g2.setComposite(old);
        g2.setStroke(new BasicStroke(1f));
    }
}
