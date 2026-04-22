package chronoshift.entities;

import chronoshift.ai.GhostAI;
import chronoshift.core.Camera;

import java.awt.*;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static chronoshift.core.GameConstants.*;

public class Ghost {

    public int x, y;
    private final List<Point> tape;   // recorded player path for replay
    private int tapeIdx = 0;
    private int tickFrame = 0;

    private final Deque<Point> trail = new ArrayDeque<>();

    // Robot palette
    private static final Color METAL  = new Color(0x888780);
    private static final Color EYE_N  = new Color(0x378ADD);
    private static final Color EYE_B  = new Color(0xE24B4A); // blink
    private static final Color EYE_F  = new Color(0x85B7EB); // frozen
    private static final Color LIGHT  = new Color(0xB4B2A9);
    private static final Color DARK   = new Color(0x444441);
    private static final Color ANTENNA= new Color(0x378ADD);
    private static final Color FROZEN_RING = new Color(0x85B7EB);

    // 0=transparent, 1=METAL, 2=EYE, 3=LIGHT, 4=DARK, 5=LIGHT2
    private static final int[][] SPRITE = {
        {0,1,1,1,1,1,0},
        {1,4,1,1,1,4,1},
        {1,2,4,1,4,2,1},
        {1,4,1,1,1,4,1},
        {1,3,1,1,1,3,1},
        {1,1,3,3,3,1,1},
        {1,0,1,0,1,0,1}
    };

    public Ghost(List<Point> tape) {
        this.tape = tape;
        if (!tape.isEmpty()) {
            this.x = tape.get(0).x;
            this.y = tape.get(0).y;
        }
    }

    public void step(GhostAI ai, int playerX, int playerY, boolean frozen) {
        if (frozen) return;
        tickFrame++;

        // Add current position to trail
        trail.addLast(new Point(x, y));
        if (trail.size() > GHOST_TRAIL) trail.pollFirst();

        ai.move(this, tape, tapeIdx, playerX, playerY);
        tapeIdx++;
    }

    /** Called by GhostAI to update position */
    public void setPos(int nx, int ny) {
        this.x = nx;
        this.y = ny;
    }

    public void render(Graphics2D g2, Camera cam, boolean frozen) {
        if (!cam.inView(x, y)) return;

        int sx = cam.toScreenX(x);
        int sy = cam.toScreenY(y);
        double wobble = Math.sin(tickFrame * 0.11 + x) * 1.5;

        boolean blink = (tickFrame / 12) % 9 == 0;
        Color eyeCol = frozen ? EYE_F : blink ? EYE_B : EYE_N;
        Color[] pal = {null, METAL, eyeCol, LIGHT, DARK, LIGHT};

        Composite old = g2.getComposite();
        if (frozen) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));

        drawSprite(g2, SPRITE, sx + 1, (int)(sy + 2 + wobble), 4, pal);

        g2.setComposite(old);

        // Antenna
        g2.setColor(ANTENNA);
        g2.fillRect(sx + CELL / 2 - 1, (int)(sy - 3 + Math.sin(tickFrame * 0.1) * 1), 2, 5);
        g2.fillRect(sx + CELL / 2 - 2, sy - 5, 4, 3);

        // Frozen ring
        if (frozen) {
            Composite fc = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            g2.setColor(FROZEN_RING);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(sx + 2, sy + 2, CELL - 4, CELL - 4, 4, 4);
            g2.setStroke(new BasicStroke(1f));
            g2.setComposite(fc);
        }
    }

    public void renderTrail(Graphics2D g2, Camera cam) {
        Composite old = g2.getComposite();
        int i = 0;
        int sz = trail.size();
        for (Point p : trail) {
            if (!cam.inView(p.x, p.y)) { i++; continue; }
            float alpha = 0.03f + 0.06f * ((float) i / sz);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(METAL);
            int sx = cam.toScreenX(p.x);
            int sy = cam.toScreenY(p.y);
            g2.fillRoundRect(sx + 4, sy + 4, CELL - 8, CELL - 8, 3, 3);
            i++;
        }
        g2.setComposite(old);
    }

    private void drawSprite(Graphics2D g2, int[][] pixels, int ox, int oy, int size, Color[] pal) {
        for (int r = 0; r < pixels.length; r++) {
            for (int c = 0; c < pixels[r].length; c++) {
                int code = pixels[r][c];
                if (code == 0 || code >= pal.length || pal[code] == null) continue;
                g2.setColor(pal[code]);
                g2.fillRect(ox + c * size, oy + r * size, size, size);
            }
        }
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public List<Point> getTape() { return tape; }
    public int getTapeIdx() { return tapeIdx; }
}
