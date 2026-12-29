package game;

import commandable.Player;
import commandable.ShipType;
import staticManagers.ScoreManager;
import staticManagers.SoundFX;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Main gameplay panel hosting the 16-bit Star Wars sectors, Empire waves, and arcade HUD.
 */
public class Game extends JPanel {
    private static final long serialVersionUID = 1L;
    private SpaceAdventure window;
    private Player player;
    private Timer gameLoopTimer;
    private Level currentLevel;
    private int numLevel = 0;
    private long lastTickNs = System.nanoTime();

    @SuppressWarnings("serial")
    private List<Level> levels = new ArrayList<Level>() {{
        add(new Level(Game.this, "Tatooine Orbit",       1, 0, 5, 1, 1, 0, 1, null, 0));
        add(new Level(Game.this, "Hoth Asteroid Field",  2, 1, 6, 2, 1, 1, 1, null, 0));
        add(new Level(Game.this, "Endor Sanctuary Moon", 3, 1, 5, 3, 1, 1, 1, "DARTH VADER'S TIE ADVANCED", 22));
        add(new Level(Game.this, "Mustafar Lava Rim",    4, 2, 7, 3, 1, 0, 1, null, 0));
        add(new Level(Game.this, "Bespin Cloud City",    5, 2, 8, 4, 1, 1, 1, null, 0));
        add(new Level(Game.this, "Death Star Assault",   6, 0, 5, 2, 2, 1, 2, "THE DEATH STAR", "death_star", 55));
        add(new Level(Game.this, "Scarif Shield Gate",   7, 3, 9, 5, 1, 1, 2, null, 0));
        add(new Level(Game.this, "Exegol Sith Fleet",    8, 4, 10, 6, 2, 1, 2, null, 0));
        add(new Level(Game.this, "Death Star Trench",    9, 3, 8, 5, 2, 2, 2, "DEATH STAR OVERLORD", 45));
    }};

    public Game(SpaceAdventure window) {
        this(window, ShipType.MILLENNIUM_FALCON);
    }

    public Game(SpaceAdventure window, ShipType shipType) {
        this.window = window;
        this.player = new Player(new Point(40, SpaceAdventure.YUPPERBOUND / 2 - 20), shipType);
        player.setLevel(levels.get(0));
        currentLevel = levels.get(0);
        ScoreManager.loadHighscore();

        setFocusable(true);
        addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}

            @Override
            public void keyReleased(KeyEvent e) {
                player.resetCommand(e.getKeyCode());
            }

            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_P:
                        toggleGameLoop();
                        repaint();
                        break;
                    case KeyEvent.VK_M:
                        toggleMenu();
                        repaint();
                        break;
                    case KeyEvent.VK_S:
                        if (!e.isControlDown()) {
                            SoundFX.toggleMute();
                            repaint();
                        }
                        break;
                    default:
                        player.setCommand(e.getKeyCode());
                }
            }
        });

        gameLoopTimer = new Timer(20, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent a) {
                long now = System.nanoTime();
                long dtMs = Math.max(1, Math.min(50, (now - lastTickNs) / 1_000_000L));
                lastTickNs = now;

                player.update(dtMs);
                player.updateMissiles();
                currentLevel.updateLevel(dtMs);

                if (!player.isAlive()) {
                    gameLoopTimer.stop();
                    currentLevel.stop();
                    player.resetCommands();
                    ScoreManager.handleScore(player.getScore());
                    Game.this.window.setCurrentPanel(Game.this.window.getPanel("gameOver"));
                    repaint();
                    return;
                }

                if (currentLevel.levelCompleted()) {
                    gameLoopTimer.stop();
                    currentLevel.stop();
                    player.resetCommands();

                    if (lastLevel()) {
                        ScoreManager.handleScore(player.getScore());
                        Game.this.window.setCurrentPanel(Game.this.window.getPanel("gameOver"));
                    } else {
                        Game.this.window.setCurrentPanel(Game.this.window.getPanel("levelCompleted"));
                    }
                    repaint();
                    return;
                }

                repaint();
                Toolkit.getDefaultToolkit().sync();
            }
        });
    }

    public void toggleMenu() {
        toggleGameLoop();
        if (gameLoopTimer.isRunning()) {
            window.setCurrentPanel(window.getPanel("game"));
        } else {
            window.setCurrentPanel(window.getPanel("pausMenu"));
        }
    }

    private void toggleGameLoop() {
        if (gameLoopTimer.isRunning()) {
            gameLoopTimer.stop();
            currentLevel.stop();
        } else {
            lastTickNs = System.nanoTime();
            gameLoopTimer.start();
            currentLevel.start();
        }
    }

    public void startGame() {
        lastTickNs = System.nanoTime();
        gameLoopTimer.start();
        currentLevel.start();
    }

    public void nextLevel() {
        currentLevel = levels.get(++numLevel);
        player.setLevel(currentLevel);
    }

    public boolean lastLevel() {
        return numLevel == (levels.size() - 1);
    }

    public Level getCurrentLevel() {
        return currentLevel;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isRunning() {
        return gameLoopTimer.isRunning();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        int sx = currentLevel.getShakeOffsetX();
        int sy = currentLevel.getShakeOffsetY();
        g2.translate(sx, sy);

        currentLevel.drawBackground(g2);
        currentLevel.drawLevel(g2);
        player.drawYourself(g2);
        player.drawMissiles(g2);

        g2.translate(-sx, -sy);

        drawHud(g2);

        if (!gameLoopTimer.isRunning() && player.isAlive() && !currentLevel.levelCompleted()) {
            g2.setColor(new Color(0, 0, 0, 155));
            g2.fillRect(0, 0, SpaceAdventure.XUPPERBOUND, SpaceAdventure.YUPPERBOUND);
            g2.setColor(new Color(255, 212, 59));
            g2.setFont(new Font("Monospaced", Font.BOLD, 36));
            String msg = "PAUSED";
            int textWidth = g2.getFontMetrics().stringWidth(msg);
            g2.drawString(msg, (SpaceAdventure.XUPPERBOUND - textWidth) / 2, SpaceAdventure.YUPPERBOUND / 2 - 12);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Monospaced", Font.PLAIN, 16));
            String sub = "Press P to resume  •  M for Hangar Menu";
            int subWidth = g2.getFontMetrics().stringWidth(sub);
            g2.drawString(sub, (SpaceAdventure.XUPPERBOUND - subWidth) / 2, SpaceAdventure.YUPPERBOUND / 2 + 24);
        }
    }

    private void drawHud(Graphics2D g2) {
        // Top HUD Strip
        g2.setColor(new Color(8, 12, 22, 195));
        g2.fillRect(0, 0, SpaceAdventure.XUPPERBOUND, 34);
        g2.setColor(new Color(65, 90, 130));
        g2.drawLine(0, 34, SpaceAdventure.XUPPERBOUND, 34);

        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2.setColor(new Color(255, 212, 59));
        g2.drawString(player.getShipType().displayName.toUpperCase(), 14, 22);

        // Segmented Hull Bar
        int hullX = 200;
        int maxLife = player.getMaxLife();
        for (int i = 0; i < maxLife; i++) {
            g2.setColor(i < player.getLife() ? new Color(75, 230, 120) : new Color(45, 50, 62));
            g2.fillRect(hullX + i * 20, 11, 16, 12);
            g2.setColor(Color.BLACK);
            g2.drawRect(hullX + i * 20, 11, 16, 12);
        }

        // Sector & Remaining Enemies
        String sectorText = "SECTOR " + currentLevel.getLevel() + ": " + currentLevel.getName().toUpperCase()
                + "  •  KILLS: " + currentLevel.getEnemiesDefeated() + "/" + currentLevel.getTargetKills();
        g2.setColor(new Color(145, 220, 255));
        int secW = g2.getFontMetrics().stringWidth(sectorText);
        g2.drawString(sectorText, (SpaceAdventure.XUPPERBOUND - secW) / 2, 22);

        // Score & Highscore & Combo
        g2.setColor(Color.WHITE);
        g2.drawString("SCORE: " + player.getScore(), 940, 22);
        g2.setColor(new Color(255, 212, 59));
        g2.drawString("BEST: " + ScoreManager.getHighscore(), 1070, 22);

        if (currentLevel.getComboCount() > 1) {
            g2.setColor(new Color(255, 165, 55));
            g2.drawString("x" + currentLevel.getComboCount(), 1190, 22);
        }

        g2.setColor(SoundFX.isMuted() ? new Color(220, 80, 80) : new Color(130, 235, 160));
        g2.drawString(SoundFX.isMuted() ? "[MUTE]" : "[SFX]", 1235, 22);

        // Bottom HUD Strip
        g2.setColor(new Color(8, 12, 22, 195));
        g2.fillRect(0, SpaceAdventure.YUPPERBOUND - 32, SpaceAdventure.XUPPERBOUND, 32);
        g2.setColor(new Color(65, 90, 130));
        g2.drawLine(0, SpaceAdventure.YUPPERBOUND - 32, SpaceAdventure.XUPPERBOUND, SpaceAdventure.YUPPERBOUND - 32);

        // Special Ability Bar
        double ready = player.getSpecialReadyRatio();
        g2.setFont(new Font("Monospaced", Font.BOLD, 12));
        g2.setColor(ready >= 1.0 ? new Color(95, 235, 255) : new Color(165, 175, 195));
        g2.drawString("SPECIAL [E/SHIFT]:", 14, SpaceAdventure.YUPPERBOUND - 12);
        g2.setColor(new Color(30, 38, 52));
        g2.fillRect(155, SpaceAdventure.YUPPERBOUND - 22, 150, 12);
        g2.setColor(ready >= 1.0 ? new Color(95, 235, 255) : new Color(65, 135, 210));
        g2.fillRect(155, SpaceAdventure.YUPPERBOUND - 22, (int) (150 * ready), 12);
        g2.setColor(Color.WHITE);
        g2.drawRect(155, SpaceAdventure.YUPPERBOUND - 22, 150, 12);
        if (ready >= 1.0) {
            g2.setColor(new Color(255, 212, 59));
            g2.drawString("READY!", 315, SpaceAdventure.YUPPERBOUND - 12);
        }

        // Active Powerup Indicators
        int px = 400;
        if (player.isInvisible()) {
            g2.setColor(new Color(100, 225, 255));
            g2.drawString("CLOAKED", px, SpaceAdventure.YUPPERBOUND - 12);
            px += 80;
        }
        if (player.isRapidFire()) {
            g2.setColor(new Color(255, 210, 65));
            g2.drawString("RAPID FIRE!", px, SpaceAdventure.YUPPERBOUND - 12);
        }

        g2.setColor(new Color(185, 195, 215));
        g2.drawString("[P] Pause   [M] Menu   [S] Mute SFX", 980, SpaceAdventure.YUPPERBOUND - 12);
    }
}
