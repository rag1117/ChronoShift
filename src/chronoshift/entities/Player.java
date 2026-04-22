package chronoshift.entities;

import chronoshift.core.Camera;
import chronoshift.util.Direction;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

import static chronoshift.core.GameConstants.*;

public class Player {

    public int x, y;
    public boolean shieldActive;

    // Path recorded for ghost replay
    private final List<Point> path = new ArrayList<>();
    private int tickFrame = 0;

    // Skin palette – Explorer
    private static final Color SKIN   = new Color(0xF4C77A);
    private static final Color SHIRT  = new Color(0x4F8EF7);
    private static final Color DARK   = new Color(0x2C2C2A);
    private static final Color WHITE  = Color.WHITE;
    private static final Color ACCENT = new Color(0xE85D24);
    private static final Color HAIR   = new Color(0x8B5E3C);
    private static final Color HLITE  = new Color(0xC8A060);
    private static final Color SHIELD_COLOR = new Color(0x7F77DD);

    // Pixel art: 0=transparent, 1..7 mapped to palette above
    private static final int[][] HEAD = {
        {0,1,1,1,0},
        {1,1,1,1,1},
        {1,4,1,4,1},
        {1,3,1,3,1},
        {1,1,7,1,1},
        {0,1,6,1,0}
    };
    private static final int[][] BODY = {
        {0,2,2,2,0},
        {2,2,2,2,2},
        {2,5,2,5,2},
        {0,2,2,2,0}
    };
    private static final Color[] PALETTE = {
        null, SKIN, SHIRT, DARK, WHITE, ACCENT, HAIR, HLITE
    };

    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        path.add(new Point(x, y));
    }

    /** Move the player in a direction. Returns true if move was valid. */
    public boolean move(Direction dir) {
        int nx = x + dir.dx;
        int ny = y + dir.dy;
        if (nx < 0 || nx >= WORLD_COLS || ny < 0 || ny >= WORLD_ROWS) return false;
        x = nx;
        y = ny;
        path.add(new Point(x, y));
        tickFrame++;
        return true;
    }

    /** Snapshot of path for a new ghost. */
    public List<Point> getPathSnapshot() {
        return new ArrayList<>(path);
    }

    public void render(Graphics2D g2, Camera cam) {
        int sx = cam.toScreenX(x);
        int sy = cam.toScreenY(y);
        double bob = Math.sin(tickFrame * 0.18) * 1.2;
        boolean legLeft = Math.sin(tickFrame * 0.22) > 0;

        drawSprite(g2, HEAD, sx + 1, (int)(sy + 2 + bob), 5);
        drawSprite(g2, BODY, sx + 1, (int)(sy + 32 + bob), 5);

        // Legs
        g2.setColor(DARK);
        g2.fillRect(sx + 6, (int)(sy + 52 + bob), 4, legLeft ? 10 : 7);
        g2.fillRect(sx + 17, (int)(sy + 52 + bob), 4, legLeft ? 7 : 10);

        // Shield ring
        if (shieldActive) {
            g2.setColor(SHIELD_COLOR);
            Composite old = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(sx + 1, sy + 1, CELL - 2, CELL - 2);
            g2.setComposite(old);
            g2.setStroke(new BasicStroke(1f));
        }
    }

    private void drawSprite(Graphics2D g2, int[][] pixels, int ox, int oy, int size) {
        for (int r = 0; r < pixels.length; r++) {
            for (int c = 0; c < pixels[r].length; c++) {
                int code = pixels[r][c];
                if (code == 0 || code >= PALETTE.length || PALETTE[code] == null) continue;
                g2.setColor(PALETTE[code]);
                g2.fillRect(ox + c * size, oy + r * size, size, size);
            }
        }
    }
}
