package powerups;

import commandable.Player;
import game.Level;
import staticManagers.PixelArtSprites;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.image.BufferedImage;

/**
 * The Invisible class is the powerup that activates a cloaking field for the player.
 */
public class Invisible extends Powerup {
    private final BufferedImage icon;

    public Invisible(Point position, int speed, int direction, int startDelay, Level level) {
        super(position, "powerup_cloak", speed, 1, 28, 20, direction, startDelay, level);
        this.icon = PixelArtSprites.get("powerup_cloak", 2);
    }

    @Override
    public void drawYourself(Graphics g) {
        g.drawImage(icon, getX(), getY(), null);
    }

    @Override
    public void activate(Player player) {
        player.makeInvisible();
    }
}
