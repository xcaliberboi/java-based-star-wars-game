package commandable;

import game.Level;
import game.SpaceAdventure;
import staticManagers.SoundFX;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;

/**
 * Fast Imperial TIE Interceptor that weaves in a sine-wave pattern and fires twin green lasers.
 */
public class TieInterceptor extends Enemy {
    private double phase;

    public TieInterceptor(Point position, int speed, int life, int direction, int firingSpeed, int startDelay, Level myLevel) {
        super(position, "tie_interceptor", 3, speed, life, direction, firingSpeed, startDelay, myLevel);
        this.phase = Math.random() * Math.PI * 2;
    }

    @Override
    public void move(int keyCode) {
        decX();
        if (isAlive()) {
            phase += 0.09;
            int dy = (int) Math.round(Math.sin(phase) * 3);
            if (dy > 0 && getY() + dy < SpaceAdventure.YUPPERBOUND - getHeight() - 40) {
                setSpeed(dy);
                addY();
            } else if (dy < 0 && getY() + dy > 40) {
                setSpeed(-dy);
                decY();
            }
            setSpeed(3);
        } else {
            setSpeed(5);
            addY();
        }

        if (objectOutOfBounds()) {
            getLevel().removeEnemy(this);
        }
    }

    @Override
    public void shoot() {
        SoundFX.playLaser(false);
        getFiredMissiles().add(new Missile(
            new Point(getX() - 10, getY() + 6),
            -(getSpeed() + 12), 0, 15, 4, 1, false,
            this, new Color(110, 255, 130), new Color(35, 210, 70)
        ));
        getFiredMissiles().add(new Missile(
            new Point(getX() - 10, getY() + getHeight() - 10),
            -(getSpeed() + 12), 0, 15, 4, 1, false,
            this, new Color(110, 255, 130), new Color(35, 210, 70)
        ));
    }

    @Override
    public void drawYourself(Graphics g) {
        drawSpriteAndBar(g);
    }

    @Override
    public int getScoreToGive() {
        return 150;
    }
}
