package chronoshift.ai;

import chronoshift.entities.Ghost;

import java.awt.Point;
import java.util.List;
import java.util.Random;

import static chronoshift.core.GameConstants.*;

/**
 * Strategy interface for ghost movement.
 * Swap implementations at runtime via the AI slider.
 */
public interface GhostAI {

    void move(Ghost ghost, List<Point> tape, int tapeIdx, int playerX, int playerY);

    // -------------------------------------------------------------------------
    //  Mode 1 — Replay
    // -------------------------------------------------------------------------
    class ReplayAI implements GhostAI {
        @Override
        public void move(Ghost ghost, List<Point> tape, int tapeIdx, int playerX, int playerY) {
            if (tapeIdx < tape.size()) {
                Point p = tape.get(tapeIdx);
                ghost.setPos(p.x, p.y);
            }
        }
    }

    // -------------------------------------------------------------------------
    //  Mode 2 — Hunter (greedy, moves toward current player position)
    // -------------------------------------------------------------------------
    class HunterAI implements GhostAI {
        private static final Random RNG = new Random();

        @Override
        public void move(Ghost ghost, List<Point> tape, int tapeIdx, int playerX, int playerY) {
            greedyStep(ghost, playerX, playerY);
        }

        protected void greedyStep(Ghost ghost, int tx, int ty) {
            int dx = tx - ghost.getX();
            int dy = ty - ghost.getY();

            int nx = ghost.getX();
            int ny = ghost.getY();

            if (Math.abs(dx) >= Math.abs(dy)) {
                nx += Integer.signum(dx);
            } else {
                ny += Integer.signum(dy);
            }

            if (nx >= 0 && nx < WORLD_COLS && ny >= 0 && ny < WORLD_ROWS) {
                ghost.setPos(nx, ny);
            }
        }
    }

    // -------------------------------------------------------------------------
    //  Mode 3 — Predictor (targets where the player is about to move)
    // -------------------------------------------------------------------------
    class PredictorAI extends HunterAI {
        private int lastPlayerX = -1;
        private int lastPlayerY = -1;
        private int predX, predY;

        @Override
        public void move(Ghost ghost, List<Point> tape, int tapeIdx, int playerX, int playerY) {
            // Extrapolate player trajectory one step ahead
            int velX = playerX - lastPlayerX;
            int velY = playerY - lastPlayerY;
            predX = playerX + (lastPlayerX == -1 ? 0 : velX);
            predY = playerY + (lastPlayerY == -1 ? 0 : velY);
            predX = Math.max(0, Math.min(WORLD_COLS - 1, predX));
            predY = Math.max(0, Math.min(WORLD_ROWS - 1, predY));
            lastPlayerX = playerX;
            lastPlayerY = playerY;
            greedyStep(ghost, predX, predY);
        }
    }

    // -------------------------------------------------------------------------
    //  Factory
    // -------------------------------------------------------------------------
    static GhostAI forMode(int mode) {
        return switch (mode) {
            case 2  -> new HunterAI();
            case 3  -> new PredictorAI();
            default -> new ReplayAI();
        };
    }
}
