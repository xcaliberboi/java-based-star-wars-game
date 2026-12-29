package menus;

import game.SpaceAdventure;
import game.Starfield;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Pause menu overlay panel.
 */
public class PausMenu extends JPanel {
    private static final long serialVersionUID = 1L;
    private SpaceAdventure window;
    private final Starfield starfield = new Starfield(2);

    public PausMenu(SpaceAdventure window) {
        this.window = window;
        setLayout(null);
        setFocusable(true);

        JButton btnPlay    = StartMenu.createArcadeButton("RESUME", new Color(255, 210, 55), Color.BLACK);
        JButton btnNewGame = StartMenu.createArcadeButton("RESTART", new Color(45, 135, 235), Color.WHITE);
        JButton btnHangar  = StartMenu.createArcadeButton("HANGAR", new Color(70, 82, 105), Color.WHITE);
        JButton btnExit    = StartMenu.createArcadeButton("EXIT", new Color(165, 45, 55), Color.WHITE);

        int cx = SpaceAdventure.XUPPERBOUND / 2;
        int y = SpaceAdventure.YUPPERBOUND / 2 + 20;
        btnPlay.setBounds(cx - 230, y, 140, 38);
        btnNewGame.setBounds(cx - 75, y, 140, 38);
        btnHangar.setBounds(cx + 80, y, 140, 38);
        btnExit.setBounds(cx - 70, y + 55, 140, 34);

        add(btnPlay);
        add(btnNewGame);
        add(btnHangar);
        add(btnExit);

        btnPlay.addActionListener(e -> PausMenu.this.window.getGame().toggleMenu());
        btnExit.addActionListener(e -> System.exit(0));
        btnHangar.addActionListener(e -> PausMenu.this.window.setCurrentPanel(PausMenu.this.window.getPanel("startMenu")));
        btnNewGame.addActionListener(e -> {
            PausMenu.this.window.startNewGame();
            PausMenu.this.window.getGame().startGame();
            PausMenu.this.window.setCurrentPanel(PausMenu.this.window.getPanel("game"));
        });

        addKeyListener(new KeyListener() {
            @Override public void keyTyped(KeyEvent e) {}
            @Override public void keyReleased(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_M || e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    PausMenu.this.window.getGame().toggleMenu();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        starfield.draw(g2);

        g2.setColor(new Color(12, 16, 30, 210));
        g2.fillRoundRect(SpaceAdventure.XUPPERBOUND / 2 - 280, 180, 560, 260, 16, 16);
        g2.setColor(new Color(255, 212, 59));
        g2.drawRoundRect(SpaceAdventure.XUPPERBOUND / 2 - 280, 180, 560, 260, 16, 16);

        g2.setFont(new Font("Monospaced", Font.BOLD, 38));
        String title = "MISSION PAUSED";
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (SpaceAdventure.XUPPERBOUND - tw) / 2, 245);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 15));
        g2.setColor(new Color(155, 215, 255));
        String sub = "Sector " + window.getGame().getCurrentLevel().getLevel() + ": " + window.getGame().getCurrentLevel().getName();
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.drawString(sub, (SpaceAdventure.XUPPERBOUND - sw) / 2, 285);
    }
}
