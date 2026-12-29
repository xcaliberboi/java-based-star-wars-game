package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * Floating score / combo popup text.
 */
public class FloatingText {
    private double x, y;
    private final String text;
    private final Color color;
    private long lifeMs;
    private final long maxLifeMs;

    public FloatingText(double x, double y, String text, Color color, long durationMs) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
        this.lifeMs = durationMs;
        this.maxLifeMs = durationMs;
    }

    public boolean isAlive() {
        return lifeMs > 0;
    }

    public void update(long dtMs) {
        y -= 0.7 * (dtMs / 20.0);
        lifeMs -= dtMs;
    }

    public void draw(Graphics2D g2) {
        if (lifeMs <= 0) return;
        int alpha = Math.max(0, Math.min(255, (int) (255 * ((double) lifeMs / maxLifeMs))));
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(new Color(0, 0, 0, alpha));
        g2.drawString(text, (int) x + 1, (int) y + 1);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g2.drawString(text, (int) x, (int) y);
    }
}
