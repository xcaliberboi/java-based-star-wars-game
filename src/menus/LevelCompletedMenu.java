package menus;

import game.SpaceAdventure;
import game.Starfield;
import staticManagers.PixelArtSprites;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Sector Cleared screen shown between levels.
 */
public class LevelCompletedMenu extends JPanel {
    private static final long serialVersionUID = 1L;
    private SpaceAdventure window;
    private final Starfield starfield = new Starfield(5);

    public LevelCompletedMenu(SpaceAdventure window) {
        this.window = window;
        setLayout(null);

        JButton btnNextLevel = StartMenu.createArcadeButton("NEXT SECTOR", new Color(255, 210, 55), Color.BLACK);
        JButton btnNewGame   = StartMenu.createArcadeButton("RESTART", new Color(45, 135, 235), Color.WHITE);
        JButton btnExit      = StartMenu.createArcadeButton("EXIT", new Color(165, 45, 55), Color.WHITE);

        int cx = SpaceAdventure.XUPPERBOUND / 2;
        int y = SpaceAdventure.YUPPERBOUND / 2 + 70;
        btnExit.setBounds(cx - 230, y, 140, 38);
        btnNewGame.setBounds(cx - 75, y, 140, 38);
        btnNextLevel.setBounds(cx + 80, y, 160, 38);

        add(btnExit);
        add(btnNewGame);
        add(btnNextLevel);

        btnNextLevel.addActionListener(e -> {
            LevelCompletedMenu.this.window.getGame().nextLevel();
            LevelCompletedMenu.this.window.getGame().startGame();
            LevelCompletedMenu.this.window.setCurrentPanel(LevelCompletedMenu.this.window.getPanel("game"));
        });

        btnExit.addActionListener(e -> System.exit(0));

        btnNewGame.addActionListener(e -> {
            LevelCompletedMenu.this.window.startNewGame();
            LevelCompletedMenu.this.window.getGame().startGame();
            LevelCompletedMenu.this.window.setCurrentPanel(LevelCompletedMenu.this.window.getPanel("game"));
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        starfield.draw(g2);

        g2.setColor(new Color(12, 18, 32, 215));
        g2.fillRoundRect(SpaceAdventure.XUPPERBOUND / 2 - 290, 155, 580, 300, 16, 16);
        g2.setColor(new Color(95, 235, 145));
        g2.drawRoundRect(SpaceAdventure.XUPPERBOUND / 2 - 290, 155, 580, 300, 16, 16);

        g2.setFont(new Font("Monospaced", Font.BOLD, 38));
        String title = "SECTOR CLEARED!";
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (SpaceAdventure.XUPPERBOUND - tw) / 2, 215);

        BufferedImage shipImg = PixelArtSprites.get(window.getGame().getPlayer().getShipType().spriteKey, 4);
        if (shipImg != null) {
            g2.drawImage(shipImg, (SpaceAdventure.XUPPERBOUND - shipImg.getWidth()) / 2, 235, null);
        }

        g2.setFont(new Font("Monospaced", Font.BOLD, 18));
        g2.setColor(new Color(255, 212, 59));
        String scoreStr = "CURRENT SCORE: " + window.getGame().getPlayer().getScore();
        int sw = g2.getFontMetrics().stringWidth(scoreStr);
        g2.drawString(scoreStr, (SpaceAdventure.XUPPERBOUND - sw) / 2, 330);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2.setColor(new Color(165, 215, 255));
        String ready = "Hyperdrive charged. Ready to jump to next sector!";
        int rw = g2.getFontMetrics().stringWidth(ready);
        g2.drawString(ready, (SpaceAdventure.XUPPERBOUND - rw) / 2, 362);
    }
}
