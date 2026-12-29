package game;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * 16-bit pixel explosion particle.
 */
public class Particle {
    private double x, y;
    private double vx, vy;
    private int size;
    private long lifeMs;
    private final long maxLifeMs;
    private final Color color;

    public Particle(double x, double y, double vx, double vy, int size, long maxLifeMs, Color color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.size = size;
        this.lifeMs = maxLifeMs;
        this.maxLifeMs = maxLifeMs;
        this.color = color;
    }

    public boolean isAlive() {
        return lifeMs > 0;
    }

    public void update(long dtMs) {
        double factor = dtMs / 20.0;
        x += vx * factor;
        y += vy * factor;
        vx *= 0.96;
        vy *= 0.96;
        lifeMs -= dtMs;
    }

    public void draw(Graphics2D g2) {
        if (lifeMs <= 0) return;
        int alpha = Math.max(0, Math.min(255, (int) (255 * ((double) lifeMs / maxLifeMs))));
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g2.fillRect((int) x, (int) y, size, size);
    }
}
