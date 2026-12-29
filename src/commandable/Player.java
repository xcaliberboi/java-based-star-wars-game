package commandable;

import game.GameObject;
import game.Level;
import game.SpaceAdventure;
import staticManagers.PixelArtSprites;
import staticManagers.SoundFX;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Rebel Alliance Player ship supporting multiple ShipTypes, special abilities, and powerups.
 */
public class Player extends GameObject implements Commandable {
    private static final int INVULNERABLE_DURATION_MS = 1200;
    private static final int ORIGINALPOWERUPTIME = 10000;
    private static final int RAPID_FIRE_DURATION_MS = 8000;

    private final ShipType shipType;
    private final BufferedImage sprite;
    private Level currentLevel;
    private int score = 0;
    private boolean facingRight = true;

    private boolean invisible = false;
    private long powerupTimeMs = ORIGINALPOWERUPTIME;
    private long rapidFireMs = 0;
    private long speedBoostMs = 0;

    private long fireCooldownMs = 0;
    private long specialCooldownMs = 0;
    private long invulnerableTimerMs = 0;
    private long pulseRingMs = 0;

    private List<Missile> firedMissiles = new ArrayList<Missile>();
    private Map<Integer, Boolean> commands = new HashMap<Integer, Boolean>();

    public Player(Point position, ShipType shipType) {
        super(
            position,
            shipType.spriteKey,
            shipType.speed,
            shipType.maxLife,
            PixelArtSprites.get(shipType.spriteKey, shipType.spriteScale).getWidth(),
            PixelArtSprites.get(shipType.spriteKey, shipType.spriteScale).getHeight()
        );
        this.shipType = shipType;
        this.sprite = PixelArtSprites.get(shipType.spriteKey, shipType.spriteScale);
    }

    public ShipType getShipType() {
        return shipType;
    }

    public int getMaxLife() {
        return shipType.maxLife;
    }

    @Override
    public void gainLife() {
        if (getLife() < shipType.maxLife) {
            super.gainLife();
        }
    }

    private void doCommand(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_W:
            case KeyEvent.VK_S:
            case KeyEvent.VK_A:
            case KeyEvent.VK_D:
            case KeyEvent.VK_UP:
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_RIGHT:
                move(keyCode);
                break;
            case KeyEvent.VK_SPACE:
                if (fireCooldownMs <= 0) {
                    shoot();
                    long baseCd = shipType.fireCooldownMs;
                    if (rapidFireMs > 0) baseCd = Math.max(75, baseCd / 2);
                    fireCooldownMs = baseCd;
                }
                break;
            case KeyEvent.VK_E:
            case KeyEvent.VK_SHIFT:
                activateSpecial();
                break;
        }
    }

    public void activateSpecial() {
        if (specialCooldownMs > 0) return;

        specialCooldownMs = shipType.specialCooldownMs;
        SoundFX.playSpecial();

        switch (shipType) {
            case MILLENNIUM_FALCON:
                invulnerableTimerMs = Math.max(invulnerableTimerMs, 2500);
                pulseRingMs = 450;
                if (currentLevel != null) {
                    currentLevel.clearEnemyMissiles();
                    currentLevel.spawnExplosion(getX() + getWidth() / 2, getY() + getHeight() / 2, new Color(110, 225, 255), 24);
                }
                break;

            case X_WING:
                int dirX = facingRight ? 1 : -1;
                int torpX = facingRight ? (getX() + getWidth()) : (getX() - 26);
                int topY = getY() + 6;
                int botY = getY() + getHeight() - 14;
                firedMissiles.add(new Missile(new Point(torpX, topY), 22 * dirX, 0, 26, 8, 3, true, this, Color.WHITE, new Color(255, 140, 40)));
                firedMissiles.add(new Missile(new Point(torpX, botY), 22 * dirX, 0, 26, 8, 3, true, this, Color.WHITE, new Color(255, 140, 40)));
                break;

            case A_WING:
                speedBoostMs = 2500;
                int dirA = facingRight ? 1 : -1;
                int burstX = facingRight ? (getX() + getWidth()) : (getX() - 18);
                int midY = getY() + getHeight() / 2 - 3;
                int[] vys = { -4, -2, 0, 2, 4 };
                for (int vy : vys) {
                    firedMissiles.add(new Missile(new Point(burstX, midY), 22 * dirA, vy, 18, 5, 1, false, this, shipType.laserCore, shipType.laserGlow));
                }
                break;
        }
    }

    public double getSpecialReadyRatio() {
        if (specialCooldownMs <= 0) return 1.0;
        return 1.0 - ((double) specialCooldownMs / (double) shipType.specialCooldownMs);
    }

    public boolean isRapidFire() {
        return rapidFireMs > 0;
    }

    public void activateRapidFire() {
        rapidFireMs = RAPID_FIRE_DURATION_MS;
    }

    public double getInvisibleRatio() {
        return (double) powerupTimeMs / (double) ORIGINALPOWERUPTIME;
    }

    public void setLevel(Level level) {
        currentLevel = level;
    }

    public int getScore() {
        return score;
    }

    @Override
    public void drawYourself(Graphics g) {
        int flameLen = 10 + (int) (Math.random() * 10);
        int flameX = facingRight ? (getX() - flameLen) : (getX() + getWidth() - 4);
        int coreFlameX = facingRight ? (getX() - flameLen / 2) : (getX() + getWidth() - 2);
        g.setColor(new Color(70, 200, 255, 180));
        g.fillOval(flameX, getY() + getHeight() / 2 - 6, flameLen + 4, 12);
        g.setColor(Color.WHITE);
        g.fillOval(coreFlameX, getY() + getHeight() / 2 - 3, flameLen / 2 + 2, 6);

        if (pulseRingMs > 0) {
            int radius = (int) ((450 - pulseRingMs) * 0.65);
            g.setColor(new Color(100, 225, 255, 150));
            g.drawOval(getX() + getWidth() / 2 - radius, getY() + getHeight() / 2 - radius, radius * 2, radius * 2);
        }

        boolean blinkHide = invulnerableTimerMs > 0 && ((invulnerableTimerMs / 90) % 2 == 1);
        if (!blinkHide) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            if (invisible) {
                g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.45f));
            }
            if (facingRight) {
                g2.drawImage(sprite, getX(), getY(), null);
            } else {
                g2.drawImage(sprite, getX() + getWidth(), getY(), getX(), getY() + getHeight(),
                        0, 0, sprite.getWidth(), sprite.getHeight(), null);
            }
            g2.dispose();
        }

        if (invulnerableTimerMs > 0) {
            g.setColor(new Color(100, 220, 255, 120));
            g.drawOval(getX() - 6, getY() - 6, getWidth() + 12, getHeight() + 12);
        }
    }

    @Override
    public void drawMissiles(Graphics g) {
        for (Missile m : new ArrayList<Missile>(firedMissiles)) {
            m.drawYourself(g);
        }
    }

    @Override
    public void move(int keyCode) {
        int currentSpeed = shipType.speed + (speedBoostMs > 0 ? 5 : 0);
        setSpeed(currentSpeed);
        switch (keyCode) {
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:
                if ((getY() + getSpeed()) <= (SpaceAdventure.YUPPERBOUND - getHeight() - 36)) {
                    addY();
                }
                break;
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
                if ((getY() - getSpeed()) >= 36) {
                    decY();
                }
                break;
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                facingRight = false;
                if ((getX() - getSpeed()) >= 0) {
                    decX();
                }
                break;
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                facingRight = true;
                if ((getX() + getSpeed()) <= (SpaceAdventure.XUPPERBOUND - getWidth())) {
                    addX();
                }
                break;
        }
    }

    @Override
    public boolean missileCollision(Missile missile) {
        return currentLevel != null && currentLevel.missileCollisionEnemy(missile, this);
    }

    @Override
    public void addScore(int score) {
        this.score += score;
    }

    @Override
    public void removeMissile(Missile missile) {
        firedMissiles.remove(missile);
    }

    @Override
    public void shoot() {
        SoundFX.playLaser(true);
        int dir = facingRight ? 1 : -1;
        int noseX = facingRight ? (getX() + getWidth()) : (getX() - 18);
        int midY = getY() + getHeight() / 2 - 2;

        if (shipType == ShipType.X_WING) {
            int wingX = facingRight ? (getX() + getWidth() - 8) : (getX() - 10);
            firedMissiles.add(new Missile(new Point(wingX, getY() + 4), 22 * dir, 0, 18, 4, 1, false, this, shipType.laserCore, shipType.laserGlow));
            firedMissiles.add(new Missile(new Point(wingX, getY() + getHeight() - 8), 22 * dir, 0, 18, 4, 1, false, this, shipType.laserCore, shipType.laserGlow));
        } else if (shipType == ShipType.MILLENNIUM_FALCON) {
            firedMissiles.add(new Missile(new Point(noseX, midY - 3), 23 * dir, 0, 20, 5, 1, false, this, shipType.laserCore, shipType.laserGlow));
            if (rapidFireMs > 0) {
                firedMissiles.add(new Missile(new Point(noseX, midY + 5), 23 * dir, 0, 20, 5, 1, false, this, shipType.laserCore, shipType.laserGlow));
            }
        } else {
            firedMissiles.add(new Missile(new Point(noseX, midY), 26 * dir, 0, 16, 4, 1, false, this, shipType.laserCore, shipType.laserGlow));
        }
    }

    @Override
    public void updateMissiles() {
        List<Missile> copyFired = new ArrayList<Missile>(firedMissiles);
        for (Missile m : copyFired) {
            m.update();
        }
    }

    public void update(long dtMs) {
        if (fireCooldownMs > 0) fireCooldownMs = Math.max(0, fireCooldownMs - dtMs);
        if (specialCooldownMs > 0) specialCooldownMs = Math.max(0, specialCooldownMs - dtMs);
        if (invulnerableTimerMs > 0) invulnerableTimerMs = Math.max(0, invulnerableTimerMs - dtMs);
        if (rapidFireMs > 0) rapidFireMs = Math.max(0, rapidFireMs - dtMs);
        if (speedBoostMs > 0) speedBoostMs = Math.max(0, speedBoostMs - dtMs);
        if (pulseRingMs > 0) pulseRingMs = Math.max(0, pulseRingMs - dtMs);

        if (invisible) {
            powerupTimeMs -= dtMs;
            if (powerupTimeMs <= 0) {
                invisible = false;
                powerupTimeMs = ORIGINALPOWERUPTIME;
            }
        }

        for (Map.Entry<Integer, Boolean> cmd : commands.entrySet()) {
            if (cmd.getValue()) {
                doCommand(cmd.getKey());
            }
        }
        collisionChecker();
    }

    @Override
    public void update() {
        update(20);
    }

    @Override
    public void collisionChecker() {
        if (currentLevel != null) {
            currentLevel.checkCollisionPowerup(this);
            currentLevel.checkCollisionEnemies(this);
        }
    }

    public void setCommand(int keyCode) {
        commands.put(keyCode, true);
    }

    public void resetCommand(int keyCode) {
        commands.put(keyCode, false);
    }

    public void resetCommands() {
        for (Map.Entry<Integer, Boolean> cmd : commands.entrySet()) {
            cmd.setValue(false);
        }
    }

    public void takeDamage() {
        if (!invisible && invulnerableTimerMs <= 0) {
            loseLife();
            invulnerableTimerMs = INVULNERABLE_DURATION_MS;
            SoundFX.playHit();
            if (currentLevel != null) {
                currentLevel.triggerScreenShake(10);
                currentLevel.spawnExplosion(getX() + getWidth() / 2, getY() + getHeight() / 2, new Color(255, 130, 60), 16);
            }
        }
    }

    public boolean isInvulnerable() {
        return invulnerableTimerMs > 0;
    }

    public void makeInvisible() {
        invisible = true;
        powerupTimeMs = ORIGINALPOWERUPTIME;
    }

    public boolean isInvisible() {
        return invisible;
    }
}
