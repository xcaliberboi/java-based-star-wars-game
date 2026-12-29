package game;

import commandable.*;
import powerups.*;
import staticManagers.SoundFX;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * The Level class manages a Star Wars sector's starfield, Empire fleet, powerups, VFX, and combo system.
 */
public class Level {
    private Game currentGame;
    private Starfield starfield;
    private String name;
    private int level;
    private boolean isRunning = false;
    private List<Powerup> powerups = new ArrayList<Powerup>();
    private List<Enemy> enemies = new ArrayList<Enemy>();
    private List<Particle> particles = new ArrayList<Particle>();
    private List<FloatingText> floatingTexts = new ArrayList<FloatingText>();
    private Random rnd = new Random();

    private int comboCount = 1;
    private long comboTimerMs = 0;
    private long screenShakeMs = 0;
    private final int targetKills;
    private int enemiesDefeated = 0;
    private boolean bossAlive = false;

    public Level(Game game, String name, int level, int numDestroyers, int numTieFighters, int numInterceptors,
                 int numLives, int numInvisible, int numRapidFire, String bossTitle, int bossHp) {
        this(game, name, level, numDestroyers, numTieFighters, numInterceptors, numLives, numInvisible, numRapidFire,
                bossTitle, "boss_vader", bossHp);
    }

    public Level(Game game, String name, int level, int numDestroyers, int numTieFighters, int numInterceptors,
                 int numLives, int numInvisible, int numRapidFire, String bossTitle, String bossSpriteKey, int bossHp) {
        this.currentGame = game;
        this.name = name;
        this.level = level;
        this.starfield = new Starfield(level);

        for (int i = 0; i < numDestroyers; i++) {
            int yPos = rnd.nextInt(SpaceAdventure.YUPPERBOUND - 140) + 60;
            int speed = rnd.nextInt(2) + 1;
            int firingSpeed = rnd.nextInt(2000) + 2200;
            int startDelay = rnd.nextInt(7000) + 500;
            enemies.add(new StarDestroyer(new Point(SpaceAdventure.XUPPERBOUND, yPos), speed, 6, KeyEvent.VK_A, firingSpeed, startDelay, this));
        }

        for (int i = 0; i < numTieFighters; i++) {
            int yPos = rnd.nextInt(SpaceAdventure.YUPPERBOUND - 110) + 50;
            int speed = rnd.nextInt(3) + 2;
            int firingSpeed = rnd.nextInt(1500) + 1400;
            int startDelay = rnd.nextInt(7500) + 300;
            enemies.add(new TieFighter(new Point(SpaceAdventure.XUPPERBOUND, yPos), speed, 2, KeyEvent.VK_A, firingSpeed, startDelay, this));
        }

        for (int i = 0; i < numInterceptors; i++) {
            int yPos = rnd.nextInt(SpaceAdventure.YUPPERBOUND - 120) + 55;
            int speed = rnd.nextInt(2) + 3;
            int firingSpeed = rnd.nextInt(1200) + 1200;
            int startDelay = rnd.nextInt(8000) + 600;
            enemies.add(new TieInterceptor(new Point(SpaceAdventure.XUPPERBOUND, yPos), speed, 3, KeyEvent.VK_A, firingSpeed, startDelay, this));
        }

        if (bossTitle != null) {
            bossAlive = true;
            int scale = "death_star".equals(bossSpriteKey) ? 5 : 4;
            int bossSpeed = "death_star".equals(bossSpriteKey) ? 2 : 3;
            enemies.add(new BossShip(bossTitle, bossSpriteKey, scale,
                    new Point(SpaceAdventure.XUPPERBOUND + 60, SpaceAdventure.YUPPERBOUND / 2 - 50),
                    bossSpeed, bossHp, KeyEvent.VK_A, 1300, 1800, this));
        }

        this.targetKills = enemies.size();

        for (int i = 0; i < numLives; i++) {
            int yPos = rnd.nextInt(SpaceAdventure.YUPPERBOUND - 110) + 50;
            int speed = rnd.nextInt(3) + 2;
            int startDelay = rnd.nextInt(8000) + 800;
            powerups.add(new Life(new Point(SpaceAdventure.XUPPERBOUND, yPos), speed, KeyEvent.VK_A, startDelay, this));
        }

        for (int i = 0; i < numInvisible; i++) {
            int yPos = rnd.nextInt(SpaceAdventure.YUPPERBOUND - 110) + 50;
            int speed = rnd.nextInt(3) + 2;
            int startDelay = rnd.nextInt(8000) + 1000;
            powerups.add(new Invisible(new Point(SpaceAdventure.XUPPERBOUND, yPos), speed, KeyEvent.VK_A, startDelay, this));
        }

        for (int i = 0; i < numRapidFire; i++) {
            int yPos = rnd.nextInt(SpaceAdventure.YUPPERBOUND - 110) + 50;
            int speed = rnd.nextInt(3) + 2;
            int startDelay = rnd.nextInt(8000) + 1200;
            powerups.add(new RapidFire(new Point(SpaceAdventure.XUPPERBOUND, yPos), speed, KeyEvent.VK_A, startDelay, this));
        }
    }

    public void start() { isRunning = true; }
    public void stop() { isRunning = false; }
    public boolean isRunning() { return isRunning; }

    public int getNumEnemies() { return Math.max(0, targetKills - enemiesDefeated); }
    public int getEnemiesDefeated() { return enemiesDefeated; }
    public int getTargetKills() { return targetKills; }
    public int getNumPowerups() { return powerups.size(); }
    public boolean levelCompleted() { return enemiesDefeated >= targetKills && !bossAlive; }
    public String getName() { return name; }
    public int getLevel() { return level; }

    public int getComboCount() { return comboCount; }
    public double getComboRatio() {
        return comboCount > 1 ? Math.max(0.0, (double) comboTimerMs / 2800.0) : 0.0;
    }

    public void triggerScreenShake(long durationMs) {
        screenShakeMs = Math.max(screenShakeMs, durationMs * 25);
    }

    public int getShakeOffsetX() {
        return screenShakeMs > 0 ? rnd.nextInt(9) - 4 : 0;
    }

    public int getShakeOffsetY() {
        return screenShakeMs > 0 ? rnd.nextInt(9) - 4 : 0;
    }

    public void spawnExplosion(int cx, int cy, Color baseColor, int count) {
        for (int i = 0; i < count; i++) {
            double angle = rnd.nextDouble() * Math.PI * 2;
            double speed = 1.5 + rnd.nextDouble() * 5.5;
            Color c = (i % 3 == 0) ? Color.WHITE : ((i % 2 == 0) ? baseColor : new Color(255, 220, 90));
            particles.add(new Particle(cx, cy, Math.cos(angle) * speed, Math.sin(angle) * speed, 3 + rnd.nextInt(4), 320 + rnd.nextInt(280), c));
        }
    }

    public void spawnFloatingText(int x, int y, String text, Color color) {
        floatingTexts.add(new FloatingText(x, y, text, color, 850));
    }

    public void clearEnemyMissiles() {
        for (Enemy e : new ArrayList<Enemy>(enemies)) {
            e.clearMissiles();
        }
    }

    public void updateLevel(long dtMs) {
        starfield.update(dtMs);

        if (screenShakeMs > 0) {
            screenShakeMs = Math.max(0, screenShakeMs - dtMs);
        }
        if (comboTimerMs > 0) {
            comboTimerMs -= dtMs;
            if (comboTimerMs <= 0) {
                comboCount = 1;
            }
        }

        for (Powerup powerup : new ArrayList<Powerup>(powerups)) {
            powerup.update(dtMs);
        }

        for (Enemy enemy : new ArrayList<Enemy>(enemies)) {
            enemy.update(dtMs);
            enemy.updateMissiles();
        }

        Iterator<Particle> pit = particles.iterator();
        while (pit.hasNext()) {
            Particle p = pit.next();
            p.update(dtMs);
            if (!p.isAlive()) pit.remove();
        }

        Iterator<FloatingText> fit = floatingTexts.iterator();
        while (fit.hasNext()) {
            FloatingText ft = fit.next();
            ft.update(dtMs);
            if (!ft.isAlive()) fit.remove();
        }
    }

    public void drawBackground(Graphics2D g2) {
        starfield.draw(g2);
    }

    public void drawLevel(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        for (Powerup powerup : new ArrayList<Powerup>(powerups)) {
            powerup.drawYourself(g);
        }

        for (Enemy enemy : new ArrayList<Enemy>(enemies)) {
            enemy.drawYourself(g);
            enemy.drawMissiles(g);
        }

        for (Particle p : new ArrayList<Particle>(particles)) {
            p.draw(g2);
        }

        for (FloatingText ft : new ArrayList<FloatingText>(floatingTexts)) {
            ft.draw(g2);
        }
    }

    public void removePowerup(Powerup powerup) { powerups.remove(powerup); }

    public void removeEnemy(NPC battleShip) {
        boolean wasAlive = battleShip.isAlive();
        enemies.remove(battleShip);
        if (wasAlive && enemiesDefeated + countAliveEnemies() < targetKills) {
            spawnReinforcement();
        }
    }

    private int countAliveEnemies() {
        int alive = 0;
        for (Enemy e : enemies) {
            if (e.isAlive()) alive++;
        }
        return alive;
    }

    private void spawnReinforcement() {
        int yPos = rnd.nextInt(SpaceAdventure.YUPPERBOUND - 120) + 50;
        int roll = rnd.nextInt(10);
        if (roll < 5) {
            enemies.add(new TieFighter(new Point(SpaceAdventure.XUPPERBOUND, yPos), rnd.nextInt(3) + 2, 2, KeyEvent.VK_A, rnd.nextInt(1400) + 1300, 400, this));
        } else if (roll < 8) {
            enemies.add(new TieInterceptor(new Point(SpaceAdventure.XUPPERBOUND, yPos), rnd.nextInt(2) + 3, 3, KeyEvent.VK_A, rnd.nextInt(1200) + 1200, 400, this));
        } else {
            enemies.add(new StarDestroyer(new Point(SpaceAdventure.XUPPERBOUND, yPos), 2, 6, KeyEvent.VK_A, 2200, 500, this));
        }
    }

    public void checkCollisionPowerup(Player player) {
        for (Powerup powerup : new ArrayList<Powerup>(powerups)) {
            if (powerup.getBounds().intersects(player.getBounds())) {
                powerup.activate(player);
                SoundFX.playPowerup();
                spawnFloatingText(player.getX() + 10, player.getY() - 10, "POWERUP!", new Color(110, 235, 255));
                removePowerup(powerup);
                return;
            }
        }
    }

    public void checkCollisionEnemies(Player player) {
        for (Enemy enemy : new ArrayList<Enemy>(enemies)) {
            if (enemy.isAlive() && enemy.getBounds().intersects(player.getBounds())) {
                player.takeDamage();
                enemy.takeDamage(2);
                if (!enemy.isAlive()) {
                    onEnemyDefeated(enemy);
                }
                return;
            }
        }
    }

    private void onEnemyDefeated(Enemy enemy) {
        enemiesDefeated++;
        if (enemy instanceof BossShip) {
            bossAlive = false;
        }
    }

    public boolean missileCollisionEnemy(Missile missile, Commandable owner) {
        if (missile.objectOutOfBounds()) {
            return false;
        }

        for (Enemy enemy : new ArrayList<Enemy>(enemies)) {
            if (enemy.isAlive() && enemy.getBounds().intersects(missile.getBounds())) {
                enemy.takeDamage(missile.getDamage());
                spawnExplosion(missile.getX(), missile.getY(), Color.ORANGE, 5);

                if (!enemy.isAlive()) {
                    onEnemyDefeated(enemy);
                    comboCount = Math.min(5, comboCount + 1);
                    comboTimerMs = 2800;
                    int awarded = enemy.getScoreToGive() * comboCount;
                    owner.addScore(awarded);
                    String label = comboCount > 1 ? "+" + awarded + " x" + comboCount : "+" + awarded;
                    spawnFloatingText(enemy.getX(), enemy.getY(), label, new Color(255, 225, 85));
                    if (enemy.getOriginalLife() >= 6) {
                        triggerScreenShake(12);
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean missileCollisionPlayer(Missile missile) {
        Player player = currentGame.getPlayer();
        if (player.isInvisible() || player.isInvulnerable()) {
            return false;
        }

        if (missile.getBounds().intersects(player.getBounds())) {
            comboCount = 1;
            comboTimerMs = 0;
            player.takeDamage();
            return true;
        }
        return false;
    }
}
