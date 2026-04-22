package chronoshift.util;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ParticleSystem {

    private static final Random RNG = new Random();

    private static class Particle {
        float x, y, vx, vy, life, size;
        Color color;
        Particle(float x, float y, float vx, float vy, float size, Color color) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
            this.size = size; this.color = color; this.life = 1f;
        }
    }

    private final List<Particle> particles = new ArrayList<>();

    /**
     * Spawn a burst of particles at a screen position.
     * @param sx      screen X pixel
     * @param sy      screen Y pixel
     * @param color   particle color
     * @param count   number of particles
     */
    public void burst(float sx, float sy, Color color, int count) {
        for (int i = 0; i < count; i++) {
            double angle = RNG.nextDouble() * Math.PI * 2;
            float speed  = 1.5f + RNG.nextFloat() * 3.5f;
            float size   = 2f   + RNG.nextFloat() * 3f;
            particles.add(new Particle(
                sx, sy,
                (float)(Math.cos(angle) * speed),
                (float)(Math.sin(angle) * speed),
                size, color
            ));
        }
    }

    /** Update all particles (call once per game tick). */
    public void update() {
        particles.removeIf(p -> p.life <= 0);
        for (Particle p : particles) {
            p.x    += p.vx;
            p.y    += p.vy;
            p.vx   *= 0.87f;
            p.vy   *= 0.87f;
            p.life -= 0.045f;
        }
    }

    /** Render all live particles. */
    public void render(Graphics2D g2) {
        Composite original = g2.getComposite();
        for (Particle p : particles) {
            if (p.life <= 0) continue;
            g2.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, Math.max(0f, p.life)));
            g2.setColor(p.color);
            float r = Math.max(0.5f, p.size * p.life);
            g2.fillOval((int)(p.x - r), (int)(p.y - r), (int)(r*2), (int)(r*2));
        }
        g2.setComposite(original);
    }

    public void clear() { particles.clear(); }
}
