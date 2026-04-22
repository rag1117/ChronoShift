package chronoshift.core;

import static chronoshift.core.GameConstants.*;

public class Camera {

    public double x;
    public double y;
    private double targetX;
    private double targetY;

    public Camera(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.targetX = startX;
        this.targetY = startY;
    }

    /**
     * Smoothly follow a world-tile position, keeping it centred in the viewport.
     */
    public void follow(int worldTileX, int worldTileY) {
        targetX = worldTileX - VIEW_COLS / 2.0;
        targetY = worldTileY - VIEW_ROWS / 2.0;

        // Clamp so camera never shows outside the world
        targetX = Math.max(0, Math.min(WORLD_COLS - VIEW_COLS, targetX));
        targetY = Math.max(0, Math.min(WORLD_ROWS - VIEW_ROWS, targetY));

        // Lerp toward target
        x += (targetX - x) * CAM_LERP;
        y += (targetY - y) * CAM_LERP;
    }

    /** Convert a world-tile X coordinate to screen pixels. */
    public int toScreenX(int worldTileX) {
        return (int) Math.round((worldTileX - x) * CELL);
    }

    /** Convert a world-tile Y coordinate to screen pixels. */
    public int toScreenY(int worldTileY) {
        return (int) Math.round((worldTileY - y) * CELL);
    }

    /** True if a world tile is (roughly) inside the current viewport. */
    public boolean inView(int worldTileX, int worldTileY) {
        return worldTileX >= (int) x - 1 && worldTileX <= (int) x + VIEW_COLS + 1
            && worldTileY >= (int) y - 1 && worldTileY <= (int) y + VIEW_ROWS + 1;
    }

    /** Pixel offset caused by sub-tile camera fractional position. */
    public int subPixelOffsetX() {
        return -(int) Math.round((x - Math.floor(x)) * CELL);
    }

    public int subPixelOffsetY() {
        return -(int) Math.round((y - Math.floor(y)) * CELL);
    }

    public int startCol() { return (int) Math.floor(x); }
    public int startRow() { return (int) Math.floor(y); }
}
