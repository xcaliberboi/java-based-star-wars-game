package commandable;

import game.Level;
import staticManagers.SoundFX;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;

/**
 * Heavy Imperial Star Destroyer / Cruiser firing 3-way turbolaser spreads.
 */
public class StarDestroyer extends Enemy {
    public StarDestroyer(Point position, int speed, int life, int direction, int firingSpeed, int startDelay, Level myLevel) {
        super(position, "star_destroyer", 3, speed, life, direction, firingSpeed, startDelay, myLevel);
    }

    @Override
    public void shoot() {
        SoundFX.playLaser(false);
        int mouthX = getX() - 12;
        int midY = getY() + getHeight() / 2 - 2;
        int[] vys = { -2, 0, 2 };
        for (int vy : vys) {
            getFiredMissiles().add(new Missile(
                new Point(mouthX, midY),
                -(getSpeed() + 9), vy, 16, 5, 1, false,
                this, new Color(255, 110, 95), new Color(220, 35, 45)
            ));
        }
    }

    @Override
    public void drawYourself(Graphics g) {
        drawSpriteAndBar(g);
    }

    @Override
    public int getScoreToGive() {
        return 300;
    }
}
