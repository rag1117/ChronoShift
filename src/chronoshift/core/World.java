package chronoshift.core;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

import static chronoshift.core.GameConstants.*;

public class World {

    public static final int TILE_FLOOR  = 1;
    public static final int TILE_GRASS  = 2;
    public static final int TILE_STONE  = 3;

    private static final Color[] TILE_BG = {
        null,
        new Color(0x1a1f2e),   // floor
        new Color(0x16251e),   // grass patch
        new Color(0x1e1a14),   // stone
    };

    private final int[][] tiles;
    private final Random rng = new Random();

    public World() {
        tiles = new int[WORLD_ROWS][WORLD_COLS];
        generate();
    }

    private void generate() {
        for (int r = 0; r < WORLD_ROWS; r++) {
            for (int c = 0; c < WORLD_COLS; c++) {
                double v = rng.nextDouble();
                tiles[r][c] = v < 0.04 ? TILE_GRASS : v < 0.08 ? TILE_STONE : TILE_FLOOR;
            }
        }
    }

    public int tileAt(int col, int row) {
        if (col < 0 || col >= WORLD_COLS || row < 0 || row >= WORLD_ROWS) return TILE_FLOOR;
        return tiles[row][col];
    }

    /**
     * Draw only the tiles visible through the camera viewport.
     */
    public void render(Graphics2D g2, Camera cam) {
        int startC = cam.startCol();
        int startR = cam.startRow();
        int ox     = cam.subPixelOffsetX();
        int oy     = cam.subPixelOffsetY();

        for (int r = 0; r <= VIEW_ROWS + 1; r++) {
            for (int c = 0; c <= VIEW_COLS + 1; c++) {
                int wc = startC + c;
                int wr = startR + r;
                if (wc < 0 || wc >= WORLD_COLS || wr < 0 || wr >= WORLD_ROWS) continue;

                int tile = tiles[wr][wc];
                Color bg = TILE_BG[tile];
                if (bg == null) bg = TILE_BG[1];

                int sx = ox + c * CELL;
                int sy = oy + r * CELL;

                g2.setColor(bg);
                g2.fillRect(sx, sy, CELL + 1, CELL + 1);

                if (tile == TILE_GRASS) {
                    g2.setColor(new Color(30, 100, 50, 55));
                    g2.fillRoundRect(sx + 4, sy + 4, CELL - 8, CELL - 8, 4, 4);
                } else if (tile == TILE_STONE) {
                    g2.setColor(new Color(80, 60, 20, 60));
                    g2.fillOval(sx + CELL / 2 - 5, sy + CELL / 2 - 5, 10, 10);
                }
            }
        }

        // Subtle grid lines
        g2.setColor(new Color(255, 255, 255, 7));
        for (int c = 0; c <= VIEW_COLS + 1; c++) {
            int sx = ox + c * CELL;
            g2.drawLine(sx, 0, sx, VIEW_H);
        }
        for (int r = 0; r <= VIEW_ROWS + 1; r++) {
            int sy = oy + r * CELL;
            g2.drawLine(0, sy, VIEW_W, sy);
        }
    }
}
