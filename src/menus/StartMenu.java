package menus;

import commandable.ShipType;
import game.SpaceAdventure;
import game.Starfield;
import staticManagers.PixelArtSprites;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Rebel Hangar & Ship Selection screen with animated 16-bit starfield.
 */
public class StartMenu extends JPanel {
    private static final long serialVersionUID = 1L;
    private final SpaceAdventure window;
    private final Starfield starfield = new Starfield(1);
    private final Rectangle[] shipCards = new Rectangle[3];
    private final Timer animTimer;

    public StartMenu(SpaceAdventure window) {
        this.window = window;
        setLayout(null);

        int cardW = 340;
        int cardH = 260;
        int gap = 36;
        int startX = (SpaceAdventure.XUPPERBOUND - (cardW * 3 + gap * 2)) / 2;
        int cardY = 200;
        for (int i = 0; i < 3; i++) {
            shipCards[i] = new Rectangle(startX + i * (cardW + gap), cardY, cardW, cardH);
        }

        JButton btnStartGame = createArcadeButton("LAUNCH MISSION", new Color(255, 210, 55), Color.BLACK);
        JButton btnExit      = createArcadeButton("EXIT", new Color(55, 62, 78), Color.WHITE);

        btnStartGame.setBounds((SpaceAdventure.XUPPERBOUND / 2) + 15, 505, 210, 42);
        btnExit.setBounds((SpaceAdventure.XUPPERBOUND / 2) - 225, 505, 210, 42);

        add(btnExit);
        add(btnStartGame);

        animTimer = new Timer(30, e -> {
            if (isShowing()) {
                starfield.update(30);
                repaint();
            }
        });
        animTimer.start();

        btnStartGame.addActionListener(e -> {
            animTimer.stop();
            window.startNewGame();
            window.setCurrentPanel(window.getPanel("game"));
            window.getGame().startGame();
        });

        btnExit.addActionListener(e -> System.exit(0));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                ShipType[] ships = ShipType.values();
                for (int i = 0; i < ships.length; i++) {
                    if (shipCards[i].contains(e.getPoint())) {
                        window.setSelectedShip(ships[i]);
                        repaint();
                        break;
                    }
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean overCard = false;
                for (Rectangle r : shipCards) {
                    if (r.contains(e.getPoint())) {
                        overCard = true;
                        break;
                    }
                }
                setCursor(overCard ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    public static JButton createArcadeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 16));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        starfield.draw(g2);

        // Title Banner
        g2.setFont(new Font("Monospaced", Font.BOLD, 48));
        String title = "STAR WARS: GALACTIC REBELLION";
        int titleW = g2.getFontMetrics().stringWidth(title);
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(title, (SpaceAdventure.XUPPERBOUND - titleW) / 2 + 3, 93);
        g2.setColor(new Color(255, 212, 59));
        g2.drawString(title, (SpaceAdventure.XUPPERBOUND - titleW) / 2, 90);

        g2.setFont(new Font("Monospaced", Font.BOLD, 16));
        String sub = "CHOOSE YOUR REBEL STARSHIP  •  DEFEAT THE EMPIRE FLEET";
        int subW = g2.getFontMetrics().stringWidth(sub);
        g2.setColor(new Color(145, 220, 255));
        g2.drawString(sub, (SpaceAdventure.XUPPERBOUND - subW) / 2, 130);

        // Ship Selection Cards
        ShipType[] ships = ShipType.values();
        ShipType selected = window.getSelectedShip();
        for (int i = 0; i < ships.length; i++) {
            ShipType ship = ships[i];
            Rectangle r = shipCards[i];
            boolean isSel = (ship == selected);

            g2.setColor(isSel ? new Color(25, 38, 65, 235) : new Color(14, 18, 32, 200));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 14, 14);

            g2.setColor(isSel ? new Color(255, 212, 59) : new Color(75, 95, 130));
            g2.drawRoundRect(r.x, r.y, r.width, r.height, 14, 14);
            if (isSel) {
                g2.drawRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 14, 14);
            }

            // Ship Name
            g2.setFont(new Font("Monospaced", Font.BOLD, 18));
            g2.setColor(isSel ? new Color(255, 212, 59) : Color.WHITE);
            int nameW = g2.getFontMetrics().stringWidth(ship.displayName);
            g2.drawString(ship.displayName, r.x + (r.width - nameW) / 2, r.y + 32);

            // 16-bit Sprite Preview
            BufferedImage img = PixelArtSprites.get(ship.spriteKey, 4);
            if (img != null) {
                g2.drawImage(img, r.x + (r.width - img.getWidth()) / 2, r.y + 52, null);
            }

            // Stat Bars
            drawStatBar(g2, "SPEED", ship.speed / 15.0, r.x + 24, r.y + 132, new Color(95, 225, 255));
            drawStatBar(g2, "FIRE ", (300 - ship.fireCooldownMs) / 220.0, r.x + 24, r.y + 154, new Color(255, 120, 90));
            drawStatBar(g2, "HULL ", ship.maxLife / 6.0, r.x + 24, r.y + 176, new Color(110, 235, 125));

            // Playstyle & Special
            g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
            g2.setColor(new Color(200, 215, 235));
            g2.drawString(ship.playstyleDesc, r.x + 20, r.y + 210);
            g2.setColor(new Color(255, 212, 95));
            g2.drawString(ship.specialDesc, r.x + 20, r.y + 232);
        }

        // Controls Footer
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        String controls = "CONTROLS: [WASD / ARROWS] Move   [SPACE] Fire   [E / SHIFT] Special   [P] Pause   [S] Mute";
        int ctrlW = g2.getFontMetrics().stringWidth(controls);
        g2.setColor(new Color(180, 195, 220));
        g2.drawString(controls, (SpaceAdventure.XUPPERBOUND - ctrlW) / 2, 600);
    }

    private void drawStatBar(Graphics2D g2, String label, double ratio, int x, int y, Color fill) {
        g2.setFont(new Font("Monospaced", Font.BOLD, 12));
        g2.setColor(new Color(190, 205, 225));
        g2.drawString(label, x, y + 10);
        int barX = x + 55;
        int barW = 230;
        g2.setColor(new Color(30, 35, 50));
        g2.fillRect(barX, y, barW, 10);
        g2.setColor(fill);
        g2.fillRect(barX, y, (int) (Math.max(0.15, Math.min(1.0, ratio)) * barW), 10);
        g2.setColor(new Color(80, 95, 120));
        g2.drawRect(barX, y, barW, 10);
    }
}
