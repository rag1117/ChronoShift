package chronoshift.rendering;

import chronoshift.core.Camera;
import chronoshift.entities.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

import static chronoshift.core.GameConstants.*;

public class Minimap {

    private static final Color BG         = new Color(12, 12, 24, 215);
    private static final Color PLAYER_COL = new Color(0x4F8EF7);
    private static final Color GHOST_COL  = new Color(0x888780CC);
    private static final Color ORB_COL    = new Color(0x1D9E75);
    private static final Color DANGER_COL = new Color(0xE24B4A66);
    private static final Color TRAIL_COL  = new Color(79, 142, 247, 55);
    private static final Color VIEWPORT   = new Color(255, 255, 255, 70);

    private final int mmW, mmH;

    public Minimap(int mmW, int mmH) {
        this.mmW = mmW;
        this.mmH = mmH;
    }

    public void render(Graphics2D g2, int panelX, int panelY,
                       Player player, List<Ghost> ghosts,
                       List<Orb> orbs, List<DangerZone> danger,
                       List<Point> path, Camera cam) {

        float scx = (float) mmW / WORLD_COLS;
        float scy = (float) mmH / WORLD_ROWS;

        // Background
        g2.setColor(BG);
        g2.fillRoundRect(panelX, panelY, mmW, mmH, 4, 4);

        // Trail
        g2.setColor(TRAIL_COL);
        int trailStart = Math.max(0, path.size() - 200);
        for (int i = trailStart; i < path.size() - 1; i++) {
            Point a = path.get(i), b = path.get(i + 1);
            g2.drawLine(
                panelX + (int)(a.x * scx), panelY + (int)(a.y * scy),
                panelX + (int)(b.x * scx), panelY + (int)(b.y * scy)
            );
        }

        // Danger zones
        for (DangerZone d : danger) {
            g2.setColor(DANGER_COL);
            g2.fillRect(panelX + (int)(d.x * scx), panelY + (int)(d.y * scy),
                Math.max(1, (int) scx), Math.max(1, (int) scy));
        }

        // Orbs
        g2.setColor(ORB_COL);
        for (Orb o : orbs) {
            g2.fillOval(panelX + (int)(o.x * scx), panelY + (int)(o.y * scy), 2, 2);
        }

        // Ghosts
        g2.setColor(GHOST_COL);
        for (Ghost gh : ghosts) {
            g2.fillOval(panelX + (int)(gh.getX() * scx) - 1,
                        panelY + (int)(gh.getY() * scy) - 1, 3, 3);
        }

        // Player
        g2.setColor(PLAYER_COL);
        g2.fillOval(panelX + (int)(player.x * scx) - 2,
                    panelY + (int)(player.y * scy) - 2, 5, 5);

        // Viewport rect
        g2.setColor(VIEWPORT);
        g2.setStroke(new BasicStroke(0.5f));
        g2.drawRect(panelX + (int)(cam.x * scx), panelY + (int)(cam.y * scy),
                    (int)(VIEW_COLS * scx), (int)(VIEW_ROWS * scy));
        g2.setStroke(new BasicStroke(1f));

        // Border
        g2.setColor(new Color(255, 255, 255, 45));
        g2.drawRoundRect(panelX, panelY, mmW, mmH, 4, 4);
    }
}
