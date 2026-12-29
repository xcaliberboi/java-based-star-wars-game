package commandable;

import game.Level;
import game.NPC;
import staticManagers.PixelArtSprites;
import staticManagers.SoundFX;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Superclass for all Empire Fleet enemies with hit-flash, pixel-art rendering, and delta-time AI.
 */
public abstract class Enemy extends NPC implements Commandable {
    private int direction;
    private final int originalLife;
    private Level myLevel;
    private List<Missile> firedMissiles = new ArrayList<Missile>();
    private long delayToStartMs;
    private final int firingSpeedMs;
    private long firingCooldownMs;
    private long hitFlashMs = 0;

    protected final BufferedImage sprite;
    protected final BufferedImage flashSprite;

    public Enemy(Point position, String spriteKey, int scale, int speed, int life, int direction, int firingSpeed, int startDelay, Level myLevel) {
        super(
            position,
            spriteKey,
            speed,
            life,
            PixelArtSprites.get(spriteKey, scale).getWidth(),
            PixelArtSprites.get(spriteKey, scale).getHeight()
        );
        this.sprite = PixelArtSprites.get(spriteKey, scale);
        this.flashSprite = PixelArtSprites.getWhiteFlash(spriteKey, scale);
        this.direction = direction;
        this.myLevel = myLevel;
        this.delayToStartMs = startDelay;
        this.firingSpeedMs = firingSpeed;
        this.firingCooldownMs = 900;
        this.originalLife = life;
    }

    protected Level getLevel() {
        return myLevel;
    }

    protected List<Missile> getFiredMissiles() {
        return firedMissiles;
    }

    public int getOriginalLife() {
        return originalLife;
    }

    public void takeDamage(int dmg) {
        if (!isAlive()) return;
        for (int i = 0; i < dmg; i++) {
            loseLife();
        }
        hitFlashMs = 80;
        if (!isAlive()) {
            SoundFX.playExplosion(originalLife >= 6);
            myLevel.spawnExplosion(getX() + getWidth() / 2, getY() + getHeight() / 2, getExplosionColor(), originalLife >= 6 ? 28 : 16);
        } else {
            SoundFX.playHit();
        }
    }

    protected Color getExplosionColor() {
        return new Color(255, 165, 55);
    }

    public void clearMissiles() {
        firedMissiles.clear();
    }

    public void update(long dtMs) {
        if (hitFlashMs > 0) {
            hitFlashMs = Math.max(0, hitFlashMs - dtMs);
        }

        if (delayToStartMs > 0) {
            delayToStartMs -= dtMs;
            return;
        }

        move(direction);

        if (isAlive()) {
            firingCooldownMs -= dtMs;
            if (firingCooldownMs <= 0) {
                shoot();
                firingCooldownMs = firingSpeedMs;
            }
        }
    }

    @Override
    public void update() {
        update(20);
    }

    @Override
    public void move(int keyCode) {
        decX();
        if (getLife() == 0) {
            setSpeed(5);
            addY();
        }

        if (objectOutOfBounds()) {
            myLevel.removeEnemy(this);
        }
    }

    @Override
    public boolean missileCollision(Missile missile) {
        return myLevel.missileCollisionPlayer(missile);
    }

    @Override
    public void collisionChecker() {}

    @Override
    public void addScore(int score) {}

    @Override
    public void shoot() {
        SoundFX.playLaser(false);
        firedMissiles.add(new Missile(
            new Point(getX() - 12, getY() + getHeight() / 2 - 2),
            -(getSpeed() + 10),
            0,
            14,
            4,
            1,
            false,
            this,
            new Color(110, 255, 130),
            new Color(35, 210, 70)
        ));
    }

    @Override
    public void updateMissiles() {
        List<Missile> copyFired = new ArrayList<Missile>(firedMissiles);
        for (Missile m : copyFired) {
            m.update();
        }
    }

    @Override
    public void removeMissile(Missile missile) {
        firedMissiles.remove(missile);
    }

    @Override
    public void drawMissiles(Graphics g) {
        for (Missile m : new ArrayList<Missile>(firedMissiles)) {
            m.drawYourself(g);
        }
    }

    protected void drawSpriteAndBar(Graphics g) {
        BufferedImage img = (hitFlashMs > 0 && flashSprite != null) ? flashSprite : sprite;
        g.drawImage(img, getX(), getY(), null);

        if (isAlive() && getLife() < getOriginalLife()) {
            int barW = Math.min(60, getWidth());
            int barX = getX() + (getWidth() - barW) / 2;
            int barY = getY() - 9;
            g.setColor(new Color(25, 25, 30, 200));
            g.fillRect(barX, barY, barW, 5);
            g.setColor(new Color(235, 55, 65));
            g.fillRect(barX, barY, (int) (((double) getLife() / (double) getOriginalLife()) * barW), 5);
            g.setColor(Color.BLACK);
            g.drawRect(barX, barY, barW, 5);
        }
    }
}
