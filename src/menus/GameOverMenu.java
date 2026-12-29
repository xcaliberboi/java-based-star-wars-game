package menus;

import game.SpaceAdventure;
import game.Starfield;
import staticManagers.ScoreManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Game Over / Galactic Victory screen.
 */
public class GameOverMenu extends JPanel {
    private static final long serialVersionUID = 1L;
    private SpaceAdventure window;
    private final Starfield starfield = new Starfield(9);

    public GameOverMenu(SpaceAdventure window) {
        this.window = window;
        setLayout(null);

        JButton btnNewGame = StartMenu.createArcadeButton("PLAY AGAIN", new Color(255, 210, 55), Color.BLACK);
        JButton btnHangar  = StartMenu.createArcadeButton("HANGAR", new Color(45, 135, 235), Color.WHITE);
        JButton btnExit    = StartMenu.createArcadeButton("EXIT", new Color(165, 45, 55), Color.WHITE);

        int cx = SpaceAdventure.XUPPERBOUND / 2;
        int y = SpaceAdventure.YUPPERBOUND / 2 + 100;
        btnExit.setBounds(cx - 230, y, 140, 38);
        btnHangar.setBounds(cx - 75, y, 140, 38);
        btnNewGame.setBounds(cx + 80, y, 150, 38);

        add(btnExit);
        add(btnHangar);
        add(btnNewGame);

        btnNewGame.addActionListener(e -> {
            GameOverMenu.this.window.startNewGame();
            GameOverMenu.this.window.getGame().startGame();
            GameOverMenu.this.window.setCurrentPanel(GameOverMenu.this.window.getPanel("game"));
        });

        btnHangar.addActionListener(e -> GameOverMenu.this.window.setCurrentPanel(GameOverMenu.this.window.getPanel("startMenu")));
        btnExit.addActionListener(e -> System.exit(0));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        starfield.draw(g2);

        boolean victory = window.getGame().lastLevel() && window.getGame().getCurrentLevel().levelCompleted();

        g2.setColor(new Color(12, 16, 30, 215));
        g2.fillRoundRect(SpaceAdventure.XUPPERBOUND / 2 - 290, 150, 580, 320, 16, 16);
        g2.setColor(victory ? new Color(255, 212, 59) : new Color(235, 65, 75));
        g2.drawRoundRect(SpaceAdventure.XUPPERBOUND / 2 - 290, 150, 580, 320, 16, 16);

        g2.setFont(new Font("Monospaced", Font.BOLD, 40));
        String title = victory ? "THE GALAXY IS FREE!" : "SHIP DESTROYED";
        g2.setColor(victory ? new Color(255, 212, 59) : new Color(255, 95, 95));
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (SpaceAdventure.XUPPERBOUND - tw) / 2, 220);

        if (ScoreManager.isNewHighscore()) {
            g2.setFont(new Font("Monospaced", Font.BOLD, 18));
            g2.setColor(new Color(110, 240, 150));
            String nh = "★ NEW GALACTIC RECORD! ★";
            int nhw = g2.getFontMetrics().stringWidth(nh);
            g2.drawString(nh, (SpaceAdventure.XUPPERBOUND - nhw) / 2, 260);
        }

        g2.setFont(new Font("Monospaced", Font.BOLD, 20));
        g2.setColor(Color.WHITE);
        String scoreStr = "YOUR SCORE: " + window.getGame().getPlayer().getScore();
        int sw = g2.getFontMetrics().stringWidth(scoreStr);
        g2.drawString(scoreStr, (SpaceAdventure.XUPPERBOUND - sw) / 2, 310);

        g2.setColor(new Color(255, 212, 59));
        String highStr = "HIGH SCORE: " + ScoreManager.getHighscore();
        int hw = g2.getFontMetrics().stringWidth(highStr);
        g2.drawString(highStr, (SpaceAdventure.XUPPERBOUND - hw) / 2, 345);
    }
}
