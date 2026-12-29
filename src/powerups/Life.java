package powerups;

import commandable.Player;
import game.Level;
import staticManagers.PixelArtSprites;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.image.BufferedImage;

/**
 * The Life class is the powerup that lets the player restore hull integrity.
 */
public class Life extends Powerup {
    private final BufferedImage icon;

    public Life(Point position, int speed, int direction, int startDelay, Level level) {
        super(position, "powerup_life", speed, 1, 28, 22, direction, startDelay, level);
        this.icon = PixelArtSprites.get("powerup_life", 2);
    }

    @Override
    public void drawYourself(Graphics g) {
        g.drawImage(icon, getX(), getY(), null);
    }

    @Override
    public void activate(Player player) {
        player.gainLife();
    }
}
