package chronoshift.core;

public final class GameConstants {
    private GameConstants() {}

    // World
    public static final int WORLD_COLS  = 50;
    public static final int WORLD_ROWS  = 38;
    public static final int CELL        = 28;

    // Viewport
    public static final int VIEW_COLS   = 20;
    public static final int VIEW_ROWS   = 14;
    public static final int VIEW_W      = VIEW_COLS * CELL;
    public static final int VIEW_H      = VIEW_ROWS * CELL;

    // Speeds (ms per tick)
    public static final int[] SPEED_TICKS  = {280, 190, 140, 100, 70};
    public static final String[] SPEED_LABELS = {"Slow","Normal","Fast","Faster","Blazing"};

    // Ghost AI labels
    public static final String[] AI_LABELS = {"Replay","Hunter","Predictor"};

    // Power-up durations (ms)
    public static final int SHIELD_DUR  = 8_000;
    public static final int FREEZE_DUR  = 5_000;
    public static final int BOOST_DUR   = 6_000;
    public static final int PUP_RESPAWN = 16_000;

    // Camera lerp factor
    public static final double CAM_LERP = 0.15;

    // Orb score value
    public static final int ORB_SCORE   = 5;

    // Trail length kept for rendering
    public static final int TRAIL_MAX   = 120;
    public static final int GHOST_TRAIL = 20;

    // Particle count on burst
    public static final int BURST_COUNT = 14;

    // Minimap size
    public static final int MM_W = 120;
    public static final int MM_H = 88;
}
