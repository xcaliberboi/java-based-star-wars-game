package powerups;

import commandable.*;
import game.GameObject;
import game.Level;
import java.awt.Point;

/**
 * The Powerup class is the superclass for all the powerup objects
 */
public abstract class Powerup extends GameObject {
    private int direction;
    private Level myLevel;
    private long delayToStartMs;

    public abstract void activate(Player player);

    public Powerup(Point position, String spriteName, int speed, int life, int width, int height, int direction, int startDelay, Level level) {
        super(position, spriteName, speed, life, width, height);
        this.direction = direction;
        myLevel = level;
        delayToStartMs = startDelay;
    }

    public void update(long dtMs) {
        if(delayToStartMs > 0) {
            delayToStartMs -= dtMs;
            return;
        }
        move(direction);
    }

    @Override
    public void update() {
        update(20);
    }

    @Override
    public void move(int keyCode) {
        decX();

        if(objectOutOfBounds()) {
            myLevel.removePowerup(this);
        }
    }

    @Override
    public void collisionChecker() {}
}