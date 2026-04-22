package chronoshift.entities;

import chronoshift.core.Camera;

import java.awt.*;

import static chronoshift.core.GameConstants.*;

public class PowerUp {

    public enum Type {
        SHIELD (new Color(0x7F77DD), "S", "Shield active — 8 seconds!"),
        FREEZE (new Color(0x378ADD), "F", "Ghosts frozen — 5 seconds!"),
        BOOST  (new Color(0xEF9F27), "B", "Speed boost — 6 seconds!");

        public final Color color;
        public final String symbol;
        public final String message;

        Type(Color color, String symbol, String message) {
            this.color   = color;
            this.symbol  = symbol;
            this.message = message;
        }
    }

    public final int x, y;
    public final Type type;
    private int frame = 0;

    public PowerUp(int x, int y, Type type) {
        this.x    = x;
        this.y    = y;
        this.type = type;
    }

    public void tick() { frame++; }

    public void render(Graphics2D g2, Camera cam) {
        if (!cam.inView(x, y)) return;
        int sx = cam.toScreenX(x);
        int sy = cam.toScreenY(y);

        float pulse = 0.6f + 0.4f * (float) Math.sin(frame * 0.12);

        // Glow fill
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f * pulse));
        g2.setColor(type.color);
        g2.fillRoundRect(sx + 1, sy + 1, CELL - 2, CELL - 2, 5, 5);

        // Border
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
        g2.setColor(type.color);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(sx + 1, sy + 1, CELL - 2, CELL - 2, 5, 5);

        // Symbol
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(type.symbol);
        g2.drawString(type.symbol, sx + (CELL - tw) / 2, sy + (CELL + fm.getAscent() - fm.getDescent()) / 2);

        g2.setComposite(old);
        g2.setStroke(new BasicStroke(1f));
    }
}
