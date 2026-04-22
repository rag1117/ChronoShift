package chronoshift.core;

import chronoshift.ai.GhostAI;
import chronoshift.entities.*;
import chronoshift.rendering.HUD;
import chronoshift.rendering.Minimap;
import chronoshift.sound.SoundManager;
import chronoshift.util.Direction;
import chronoshift.util.ParticleSystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static chronoshift.core.GameConstants.*;

public class GamePanel extends JPanel implements ActionListener {

    // ── Settings (adjusted via UI controls) ──────────────────────────────────
    private int ghostIntervalMs = 10_000;
    private int speedIndex      = 1;          // 0..4
    private int aiMode          = 1;          // 1=Replay 2=Hunter 3=Predictor

    // ── Game objects ─────────────────────────────────────────────────────────
    private World         world;
    private Camera        camera;
    private Player        player;
    private List<Ghost>   ghosts;
    private List<Orb>     orbs;
    private List<DangerZone> dangerZones;
    private List<PowerUp> powerUps;
    private List<Point>   playerPath;

    // ── Systems ───────────────────────────────────────────────────────────────
    private final ParticleSystem particles = new ParticleSystem();
    private final SoundManager   sound     = new SoundManager();
    private final HUD            hud       = new HUD();
    private final Minimap        minimap   = new Minimap(MM_W, MM_H);

    // ── State ─────────────────────────────────────────────────────────────────
    private GameState state      = GameState.MENU;
    private int       score      = 0;
    private int       best       = 0;
    private long      spawnCd    = 0;          // ms remaining until next ghost
    private boolean   shieldOn   = false;
    private long      shieldMs   = 0;
    private boolean   freezeOn   = false;
    private long      freezeMs   = 0;
    private boolean   boostOn    = false;
    private long      boostMs    = 0;

    // ── Timing ────────────────────────────────────────────────────────────────
    private final Timer gameTimer;
    private long        lastTick   = 0;
    private long        tickAccMs  = 0;
    private int         animFrame  = 0;

    // ── Flash overlay ─────────────────────────────────────────────────────────
    private Color flashColor = Color.RED;
    private long  flashMs    = 0;

    // ── Input ─────────────────────────────────────────────────────────────────
    private Direction moveQueue = Direction.NONE;

    // ── Offscreen buffer (double-buffering) ───────────────────────────────────
    private BufferedImage buffer;
    private Graphics2D    bufG2;

    private final Random rng = new Random();

    public GamePanel() {
        setPreferredSize(new Dimension(VIEW_W, VIEW_H));
        setBackground(new Color(0x12121f));
        setDoubleBuffered(true);
        setFocusable(true);

        bindKeys();

        gameTimer = new Timer(8, this);   // ~120 Hz repaint cadence
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public void startGame() {
        initRound();
        gameTimer.start();
        requestFocusInWindow();
    }

    /** Called from settings panel (ghost interval slider). */
    public void setGhostIntervalSeconds(int seconds) {
        ghostIntervalMs = seconds * 1_000;
    }

    /** Called from settings panel (speed slider 1-5). */
    public void setSpeedIndex(int idx) { speedIndex = Math.max(0, Math.min(4, idx - 1)); }

    /** Called from settings panel (AI mode 1-3). */
    public void setAiMode(int mode)    { aiMode = mode; }

    // ── Initialisation ────────────────────────────────────────────────────────

    private void initRound() {
        world      = new World();
        int startX = WORLD_COLS / 2;
        int startY = WORLD_ROWS / 2;

        player     = new Player(startX, startY);
        camera     = new Camera(startX - VIEW_COLS / 2.0, startY - VIEW_ROWS / 2.0);
        ghosts     = new ArrayList<>();
        orbs       = new ArrayList<>();
        dangerZones= new ArrayList<>();
        powerUps   = new ArrayList<>();
        playerPath = new ArrayList<>();
        playerPath.add(new Point(startX, startY));

        score    = 0;
        spawnCd  = ghostIntervalMs;
        shieldOn = freezeOn = boostOn = false;
        shieldMs = freezeMs = boostMs = 0;
        tickAccMs = 0;
        animFrame = 0;
        moveQueue = Direction.NONE;
        flashMs   = 0;
        particles.clear();

        spawnOrbs(12);
        spawnDangerZones(4);
        spawnPowerUp(PowerUp.Type.SHIELD);
        spawnPowerUp(PowerUp.Type.FREEZE);
        spawnPowerUp(PowerUp.Type.BOOST);

        state    = GameState.PLAYING;
        lastTick = System.currentTimeMillis();

        hud.setMessage("Arrow keys / WASD to move. Survive!", 3000);
    }

    // ── Game loop (Timer callback) ────────────────────────────────────────────

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.currentTimeMillis();
        long dt  = Math.min(now - lastTick, 80);
        lastTick = now;
        animFrame++;

        if (state == GameState.PLAYING) {
            tickAccMs += dt;
            spawnCd   -= dt;
            if (flashMs > 0) flashMs -= dt;

            // Power-up countdowns
            if (shieldOn) { shieldMs -= dt; if (shieldMs <= 0) { shieldOn = false; } }
            if (freezeOn) { freezeMs -= dt; if (freezeMs <= 0) { freezeOn = false; } }
            if (boostOn)  { boostMs  -= dt; if (boostMs  <= 0) { boostOn  = false; } }

            // Tick orbs and power-ups for animation
            orbs.forEach(Orb::tick);
            powerUps.forEach(PowerUp::tick);

            // Game tick
            int tickRate = boostOn
                ? (int)(SPEED_TICKS[speedIndex] * 0.55)
                : SPEED_TICKS[speedIndex];

            if (tickAccMs >= tickRate) {
                tickAccMs -= tickRate;
                gameTick();
            }

            // Ghost spawn
            if (spawnCd <= 0) {
                spawnCd = ghostIntervalMs;
                spawnGhost();
            }

            // Particle update
            particles.update();

            // Camera follow
            camera.follow(player.x, player.y);
        }

        repaint();
    }

    private void gameTick() {
        // 1. Move player
        if (moveQueue != Direction.NONE) {
            if (player.move(moveQueue)) {
                playerPath.add(new Point(player.x, player.y));
                score++;
            }
            moveQueue = Direction.NONE;
        }

        // 2. Move ghosts
        GhostAI ai = GhostAI.forMode(aiMode);
        if (!freezeOn) {
            for (Ghost g : ghosts) {
                g.step(ai, player.x, player.y, false);
            }
        }

        // 3. Collision checks
        checkCollisions();
    }

    private void checkCollisions() {
        if (state != GameState.PLAYING) return;

        // Danger zones
        for (DangerZone d : dangerZones) {
            if (d.x == player.x && d.y == player.y) {
                if (shieldOn) {
                    shieldOn = false;
                    triggerFlash(new Color(0x7F77DD), 400);
                    burst(player.x, player.y, new Color(0x7F77DD));
                    sound.play(SoundManager.SFX.SHIELD_HIT);
                    hud.setMessage("Shield absorbed the danger zone!", 2000);
                } else {
                    die("You stepped on a danger zone!");
                    return;
                }
            }
        }

        // Ghosts
        for (Ghost g : ghosts) {
            if (g.getX() == player.x && g.getY() == player.y) {
                if (shieldOn) {
                    shieldOn = false;
                    triggerFlash(new Color(0x7F77DD), 400);
                    burst(player.x, player.y, new Color(0x7F77DD));
                    sound.play(SoundManager.SFX.SHIELD_HIT);
                    hud.setMessage("Shield blocked your ghost!", 2000);
                } else {
                    die("Your ghost caught you!");
                    return;
                }
            }
        }

        // Orbs
        orbs.removeIf(o -> {
            if (o.x == player.x && o.y == player.y) {
                score += ORB_SCORE;
                burst(o.x, o.y, new Color(0x1D9E75));
                sound.play(SoundManager.SFX.COLLECT);
                if (orbs.size() < 5) spawnOrbs(3);
                return true;
            }
            return false;
        });

        // Power-ups
        powerUps.removeIf(p -> {
            if (p.x == player.x && p.y == player.y) {
                activatePowerUp(p.type);
                scheduleRespawn(p.type);
                return true;
            }
            return false;
        });
    }

    private void activatePowerUp(PowerUp.Type type) {
        burst(player.x, player.y, type.color);
        sound.play(switch (type) {
            case SHIELD -> SoundManager.SFX.POWERUP;
            case FREEZE -> SoundManager.SFX.FREEZE;
            case BOOST  -> SoundManager.SFX.BOOST;
        });
        switch (type) {
            case SHIELD -> { shieldOn = true; shieldMs = SHIELD_DUR; player.shieldActive = true; }
            case FREEZE -> { freezeOn = true; freezeMs = FREEZE_DUR; }
            case BOOST  -> { boostOn  = true; boostMs  = BOOST_DUR;  }
        }
        hud.setMessage(type.message, 2500);
    }

    private void scheduleRespawn(PowerUp.Type type) {
        Timer t = new Timer(PUP_RESPAWN, e -> spawnPowerUp(type));
        t.setRepeats(false);
        t.start();
    }

    private void die(String reason) {
        state = GameState.GAME_OVER;
        if (score > best) best = score;
        burst(player.x, player.y, new Color(0xE24B4A), BURST_COUNT * 2);
        triggerFlash(new Color(0xE24B4A), 800);
        sound.play(SoundManager.SFX.DEATH);
        hud.setMessage(reason + " Score: " + score, 99_999);
    }

    private void spawnGhost() {
        ghosts.add(new Ghost(player.getPathSnapshot()));
        spawnDangerZones(1);
        sound.play(SoundManager.SFX.GHOST_SPAWN);
        hud.setMessage("Ghost #" + ghosts.size() + " spawned! A new danger zone appeared.", 2500);
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Lazy init of offscreen buffer
        if (buffer == null || buffer.getWidth() != getWidth() || buffer.getHeight() != getHeight()) {
            if (bufG2 != null) bufG2.dispose();
            buffer = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            bufG2  = buffer.createGraphics();
            bufG2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,   RenderingHints.VALUE_ANTIALIAS_ON);
            bufG2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }

        Graphics2D g2 = bufG2;
        g2.setColor(new Color(0x12121f));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // World tiles
        world.render(g2, camera);

        // Player trail
        renderPlayerTrail(g2);

        // Ghost trails + bodies
        for (Ghost gh : ghosts) {
            gh.renderTrail(g2, camera);
            gh.render(g2, camera, freezeOn);
        }

        // Danger zones
        for (DangerZone d : dangerZones) d.render(g2, camera);

        // Orbs
        for (Orb o : orbs) o.render(g2, camera);

        // Power-ups
        for (PowerUp p : powerUps) p.render(g2, camera);

        // Player
        if (state != GameState.GAME_OVER) {
            player.shieldActive = shieldOn;
            player.render(g2, camera);
        }

        // Particles (drawn in screen space)
        particles.render(g2);

        // Flash overlay
        if (flashMs > 0) {
            float alpha = Math.min(1f, (float) flashMs / 800) * 0.15f;
            Composite old = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(flashColor);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setComposite(old);
        }

        // HUD
        hud.render(g2, score, best, ghosts.size(), spawnCd,
            shieldOn, shieldMs, freezeOn, freezeMs, boostOn, boostMs,
            sound.isMuted(), getWidth());

        // Minimap (top-right corner)
        int mmX = getWidth()  - MM_W - 6;
        int mmY = 46;
        minimap.render(g2, mmX, mmY, player, ghosts, orbs, dangerZones, playerPath, camera);

        // Game over overlay
        if (state == GameState.GAME_OVER) {
            hud.renderGameOver(g2, score, best, getWidth(), getHeight());
        }

        // Blit to screen
        g.drawImage(buffer, 0, 0, null);
    }

    private void renderPlayerTrail(Graphics2D g2) {
        Composite old = g2.getComposite();
        int start = Math.max(0, playerPath.size() - TRAIL_MAX);
        for (int i = start; i < playerPath.size() - 1; i++) {
            Point p = playerPath.get(i);
            if (!camera.inView(p.x, p.y)) continue;
            float alpha = 0.03f + 0.10f * ((float)(i - start) / TRAIL_MAX);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(new Color(0x4F8EF7));
            int sx = camera.toScreenX(p.x);
            int sy = camera.toScreenY(p.y);
            g2.fillRoundRect(sx + 3, sy + 3, CELL - 6, CELL - 6, 3, 3);
        }
        g2.setComposite(old);
    }

    // ── Spawning helpers ──────────────────────────────────────────────────────

    private void spawnOrbs(int n) {
        for (int i = 0; i < n; i++) {
            Point c = freeCell();
            if (c != null) orbs.add(new Orb(c.x, c.y));
        }
    }

    private void spawnDangerZones(int n) {
        for (int i = 0; i < n; i++) {
            Point c = freeCell();
            if (c != null) dangerZones.add(new DangerZone(c.x, c.y));
        }
    }

    private void spawnPowerUp(PowerUp.Type type) {
        Point c = freeCell();
        if (c != null) powerUps.add(new PowerUp(c.x, c.y, type));
    }

    private Point freeCell() {
        for (int attempt = 0; attempt < 300; attempt++) {
            int x = rng.nextInt(WORLD_COLS);
            int y = rng.nextInt(WORLD_ROWS);
            if (!isOccupied(x, y)) return new Point(x, y);
        }
        return null;
    }

    private boolean isOccupied(int x, int y) {
        if (player != null && player.x == x && player.y == y) return true;
        for (Ghost   g : ghosts)      if (g.getX() == x && g.getY() == y) return true;
        for (Orb     o : orbs)        if (o.x == x && o.y == y) return true;
        for (DangerZone d : dangerZones) if (d.x == x && d.y == y) return true;
        for (PowerUp  p : powerUps)   if (p.x == x && p.y == y) return true;
        return false;
    }

    // ── Utilities ─────────────────────────────────────────────────────────────

    private void burst(int worldX, int worldY, Color col) {
        burst(worldX, worldY, col, BURST_COUNT);
    }

    private void burst(int worldX, int worldY, Color col, int count) {
        float sx = camera.toScreenX(worldX) + CELL / 2f;
        float sy = camera.toScreenY(worldY) + CELL / 2f;
        particles.burst(sx, sy, col, count);
    }

    private void triggerFlash(Color col, long durationMs) {
        flashColor = col;
        flashMs    = durationMs;
    }

    // ── Key bindings ──────────────────────────────────────────────────────────

    private void bindKeys() {
        InputMap  im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        bindDir(im, am, "UP",    KeyEvent.VK_UP,    Direction.UP);
        bindDir(im, am, "DOWN",  KeyEvent.VK_DOWN,  Direction.DOWN);
        bindDir(im, am, "LEFT",  KeyEvent.VK_LEFT,  Direction.LEFT);
        bindDir(im, am, "RIGHT", KeyEvent.VK_RIGHT, Direction.RIGHT);
        bindDir(im, am, "W",     KeyEvent.VK_W,     Direction.UP);
        bindDir(im, am, "S",     KeyEvent.VK_S,     Direction.DOWN);
        bindDir(im, am, "A",     KeyEvent.VK_A,     Direction.LEFT);
        bindDir(im, am, "D",     KeyEvent.VK_D,     Direction.RIGHT);

        // Restart
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "restart");
        am.put("restart", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (state == GameState.GAME_OVER) initRound();
            }
        });

        // Mute
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "mute");
        am.put("mute", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { sound.toggleMute(); }
        });

        // Pause
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), "pause");
        am.put("pause", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (state == GameState.PLAYING)   state = GameState.PAUSED;
                else if (state == GameState.PAUSED) state = GameState.PLAYING;
            }
        });
    }

    private void bindDir(InputMap im, ActionMap am, String name,
                         int keyCode, Direction dir) {
        im.put(KeyStroke.getKeyStroke(keyCode, 0), name);
        am.put(name, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (state == GameState.PLAYING) moveQueue = dir;
            }
        });
    }
}
