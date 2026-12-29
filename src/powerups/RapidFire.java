package powerups;

import commandable.Player;
import game.Level;
import staticManagers.PixelArtSprites;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.image.BufferedImage;

/**
 * RapidFire powerup doubles the player's fire rate for 8 seconds.
 */
public class RapidFire extends Powerup {
    private final BufferedImage icon;

    public RapidFire(Point position, int speed, int direction, int startDelay, Level level) {
        super(position, "powerup_rapid", speed, 1, 28, 20, direction, startDelay, level);
        this.icon = PixelArtSprites.get("powerup_rapid", 2);
    }

    @Override
    public void drawYourself(Graphics g) {
        g.drawImage(icon, getX(), getY(), null);
    }

    @Override
    public void activate(Player player) {
        player.activateRapidFire();
    }
}
