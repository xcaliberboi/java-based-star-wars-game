package commandable;

import game.Level;
import game.SpaceAdventure;
import staticManagers.SoundFX;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;

/**
 * Darth Vader's TIE Advanced Boss that patrols the right side and fires multi-shot barrages.
 */
public class BossShip extends Enemy {
    private boolean movingDown = true;
    private final String bossTitle;
    private final boolean isDeathStar;
    private int volleyCount = 0;

    public BossShip(String bossTitle, Point position, int speed, int life, int direction, int firingSpeed, int startDelay, Level myLevel) {
        this(bossTitle, "boss_vader", 4, position, speed, life, direction, firingSpeed, startDelay, myLevel);
    }

    public BossShip(String bossTitle, String spriteKey, int scale, Point position, int speed, int life, int direction, int firingSpeed, int startDelay, Level myLevel) {
        super(position, spriteKey, scale, speed, life, direction, firingSpeed, startDelay, myLevel);
        this.bossTitle = bossTitle;
        this.isDeathStar = "death_star".equals(spriteKey);
    }

    @Override
    protected Color getExplosionColor() {
        return isDeathStar ? new Color(95, 255, 130) : new Color(210, 95, 255);
    }

    @Override
    public void move(int keyCode) {
        if (!isAlive()) {
            setSpeed(5);
            addY();
            if (objectOutOfBounds()) {
                getLevel().removeEnemy(this);
            }
            return;
        }

        // Enter from the right and hold position at x = XUPPERBOUND - getWidth() - 40
        int targetX = SpaceAdventure.XUPPERBOUND - getWidth() - 45;
        if (getX() > targetX) {
            decX();
        } else {
            if (movingDown) {
                addY();
                if (getY() >= SpaceAdventure.YUPPERBOUND - getHeight() - 50) {
                    movingDown = false;
                }
            } else {
                decY();
                if (getY() <= 55) {
                    movingDown = true;
                }
            }
        }
    }

    @Override
    public void shoot() {
        SoundFX.playLaser(false);
        volleyCount++;
        int mouthX = getX() - 14;
        int midY = getY() + getHeight() / 2;

        if (isDeathStar) {
            if (volleyCount % 2 == 1) {
                // Superlaser 3-way heavy green beams
                int dishY = getY() + getHeight() / 3;
                int[] vys = { -2, 0, 2 };
                for (int vy : vys) {
                    getFiredMissiles().add(new Missile(
                        new Point(mouthX, dishY),
                        -12, vy, 28, 10, 1, false,
                        this, new Color(160, 255, 175), new Color(40, 235, 85)
                    ));
                }
            } else {
                // 7-way turbolaser fan
                int[] vys = { -5, -3, -1, 0, 1, 3, 5 };
                for (int vy : vys) {
                    getFiredMissiles().add(new Missile(
                        new Point(mouthX, midY),
                        -10, vy, 16, 6, 1, false,
                        this, new Color(255, 115, 95), new Color(225, 45, 55)
                    ));
                }
            }
        } else {
            int[] vys = { -4, -2, 0, 2, 4 };
            for (int vy : vys) {
                getFiredMissiles().add(new Missile(
                    new Point(mouthX, midY),
                    -11, vy, 16, 6, 1, false,
                    this, new Color(235, 120, 255), new Color(165, 45, 235)
                ));
            }
        }
    }

    @Override
    public void drawYourself(Graphics g) {
        drawSpriteAndBar(g);

        if (isAlive()) {
            int barW = 420;
            int barX = (SpaceAdventure.XUPPERBOUND - barW) / 2;
            int barY = 48;
            g.setFont(new Font("Monospaced", Font.BOLD, 13));
            g.setColor(new Color(235, 160, 255));
            g.drawString("BOSS: " + bossTitle, barX, barY - 6);

            g.setColor(new Color(20, 10, 30, 210));
            g.fillRoundRect(barX, barY, barW, 12, 6, 6);
            int fillW = (int) (((double) getLife() / (double) getOriginalLife()) * barW);
            g.setColor(new Color(195, 55, 235));
            g.fillRoundRect(barX, barY, fillW, 12, 6, 6);
            g.setColor(Color.WHITE);
            g.drawRoundRect(barX, barY, barW, 12, 6, 6);
        }
    }

    @Override
    public int getScoreToGive() {
        return isDeathStar ? 2500 : 1000;
    }
}
