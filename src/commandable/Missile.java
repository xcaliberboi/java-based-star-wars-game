package commandable;

import game.GameObject;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;

/**
 * Glowing Star Wars laser bolt / proton torpedo fired by Commandable ships.
 */
public class Missile extends GameObject {
    private Commandable owner;
    private int vx;
    private int vy;
    private int damage;
    private boolean piercing;
    private Color coreColor;
    private Color glowColor;

    public Missile(Point position, int speed, int direction, Commandable owner, Color coreColor, Color glowColor) {
        this(position, direction == KeyEvent.VK_A ? -speed : speed, 0, 18, 5, 1, false, owner, coreColor, glowColor);
    }

    public Missile(Point position, int vx, int vy, int width, int height, int damage, boolean piercing,
                   Commandable owner, Color coreColor, Color glowColor) {
        super(position, "shot", Math.abs(vx), 1, width, height);
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.piercing = piercing;
        this.owner = owner;
        this.coreColor = coreColor;
        this.glowColor = glowColor;
    }

    public int getDamage() {
        return damage;
    }

    public boolean isPiercing() {
        return piercing;
    }

    @Override
    public void drawYourself(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();

        // Outer neon laser aura
        g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 110));
        g2.fillRoundRect(x - 3, y - 2, w + 6, h + 4, 6, 6);

        // Bright laser core
        g2.setColor(coreColor);
        g2.fillRoundRect(x, y, w, h, 4, 4);

        // White-hot center line
        g2.setColor(Color.WHITE);
        g2.fillRect(x + 2, y + Math.max(1, h / 2 - 1), Math.max(2, w - 4), Math.max(1, h / 3));
    }

    @Override
    public void move(int keyCode) {}

    @Override
    public void update() {
        if (vx > 0) {
            setSpeed(vx);
            addX();
        } else if (vx < 0) {
            setSpeed(-vx);
            decX();
        }
        if (vy > 0) {
            setSpeed(vy);
            addY();
        } else if (vy < 0) {
            setSpeed(-vy);
            decY();
        }
        collisionChecker();
    }

    @Override
    public void collisionChecker() {
        if (objectOutOfBounds()) {
            owner.removeMissile(this);
            return;
        }

        if (owner.missileCollision(this) && !piercing) {
            owner.removeMissile(this);
        }
    }
}
