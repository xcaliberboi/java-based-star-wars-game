package commandable;

import game.Level;
import java.awt.Graphics;
import java.awt.Point;

/**
 * Standard Imperial TIE Fighter.
 */
public class TieFighter extends Enemy {
    public TieFighter(Point position, int speed, int life, int direction, int firingSpeed, int startDelay, Level myLevel) {
        super(position, "tie_fighter", 3, speed, life, direction, firingSpeed, startDelay, myLevel);
    }

    @Override
    public void drawYourself(Graphics g) {
        drawSpriteAndBar(g);
    }

    @Override
    public int getScoreToGive() {
        return 100;
    }
}
