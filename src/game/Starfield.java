package game;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.util.Random;

/**
 * 3D-perspective Star Wars space environment:
 * - Z-projected 3D starfield with motion streaks
 * - 3D perspective trench/horizon grid
 * - Volumetric 3D-shaded planet with tilted front/back rings
 * - Parallax nebula clouds & drifting asteroids
 */
public class Starfield {
    private static class Star3D {
        double x, y, z;
        double prevScreenX, prevScreenY;
        Color color;
    }

    private static class Asteroid {
        double x, y, speed;
        int rx, ry;
        double angle, rotSpeed;
        Color base, highlight;
    }

    private final Star3D[] stars;
    private final Asteroid[] asteroids;
    private final Color bgTop;
    private final Color bgBottom;
    private final Color planetColor;
    private final Color planetRim;
    private final Color gridColor;
    private final int planetX;
    private final int planetY;
    private final int planetRadius;
    private final boolean hasRing;
    private final double ringTilt;
    private double gridScroll = 0;

    public Starfield(int levelIndex) {
        Random rnd = new Random(levelIndex * 1337L + 42);

        stars = new Star3D[150];
        for (int i = 0; i < stars.length; i++) {
            Star3D s = new Star3D();
            resetStar(s, rnd, true);
            stars[i] = s;
        }

        asteroids = new Asteroid[8];
        for (int i = 0; i < asteroids.length; i++) {
            Asteroid a = new Asteroid();
            a.x = rnd.nextInt(SpaceAdventure.XUPPERBOUND);
            a.y = 70 + rnd.nextInt(SpaceAdventure.YUPPERBOUND - 160);
            a.speed = 0.7 + rnd.nextDouble() * 1.4;
            a.rx = 8 + rnd.nextInt(14);
            a.ry = (int) (a.rx * (0.65 + rnd.nextDouble() * 0.3));
            a.angle = rnd.nextDouble() * Math.PI * 2;
            a.rotSpeed = (rnd.nextDouble() - 0.5) * 0.025;
            int shade = 65 + rnd.nextInt(35);
            a.base = new Color(shade, shade + 4, shade + 10, 175);
            a.highlight = new Color(shade + 45, shade + 48, shade + 55, 190);
            asteroids[i] = a;
        }

        Color[][] themes = {
            { new Color(6, 8, 22),   new Color(34, 18, 16),  new Color(215, 145, 75),  new Color(255, 200, 120), new Color(255, 165, 75)  }, // 1: Tatooine
            { new Color(5, 12, 28),  new Color(14, 34, 64),  new Color(175, 225, 255), new Color(235, 250, 255), new Color(110, 210, 255) }, // 2: Hoth
            { new Color(5, 16, 14),  new Color(12, 38, 26),  new Color(65, 155, 95),   new Color(135, 225, 155), new Color(95, 225, 135)  }, // 3: Endor
            { new Color(18, 5, 8),   new Color(54, 12, 12),  new Color(220, 65, 35),   new Color(255, 155, 65),  new Color(255, 95, 55)   }, // 4: Mustafar
            { new Color(14, 10, 30), new Color(46, 26, 54),  new Color(235, 165, 115), new Color(255, 215, 165), new Color(235, 165, 115) }, // 5: Bespin
            { new Color(12, 6, 14),  new Color(38, 10, 20),  new Color(115, 122, 134), new Color(110, 255, 130), new Color(110, 255, 130) }, // 6: Death Star Assault
            { new Color(7, 20, 24),  new Color(12, 48, 52),  new Color(65, 205, 195),  new Color(155, 245, 235), new Color(85, 225, 215)  }, // 7: Scarif
            { new Color(10, 7, 22),  new Color(34, 14, 48),  new Color(155, 95, 215),  new Color(215, 165, 255), new Color(185, 115, 255) }, // 8: Exegol
            { new Color(14, 5, 12),  new Color(42, 8, 18),   new Color(115, 120, 130), new Color(235, 65, 75),   new Color(235, 65, 75)   }, // 9: Death Star Trench
        };
        Color[] theme = themes[(levelIndex - 1) % themes.length];
        bgTop = theme[0];
        bgBottom = theme[1];
        planetColor = theme[2];
        planetRim = theme[3];
        gridColor = theme[4];
        planetX = 950 + rnd.nextInt(160);
        planetY = 120 + rnd.nextInt(110);
        planetRadius = 62 + (levelIndex % 3) * 16;
        hasRing = (levelIndex % 2 == 1);
        ringTilt = -0.28 + (levelIndex % 3) * 0.12;
    }

    private void resetStar(Star3D s, Random rnd, boolean randomZ) {
        s.x = (rnd.nextDouble() - 0.35) * 1600;
        s.y = (rnd.nextDouble() - 0.5) * 900;
        s.z = randomZ ? (0.4 + rnd.nextDouble() * 3.6) : 4.0;
        int b = 175 + rnd.nextInt(80);
        s.color = new Color(b, Math.min(255, b + 10), 255);
        double cx = SpaceAdventure.XUPPERBOUND * 0.68;
        double cy = SpaceAdventure.YUPPERBOUND * 0.45;
        s.prevScreenX = cx + s.x / s.z;
        s.prevScreenY = cy + s.y / s.z;
    }

    public void update(long dtMs) {
        double factor = dtMs / 20.0;
        Random rnd = new Random();
        double cx = SpaceAdventure.XUPPERBOUND * 0.68;
        double cy = SpaceAdventure.YUPPERBOUND * 0.45;

        for (Star3D s : stars) {
            s.prevScreenX = cx + s.x / s.z;
            s.prevScreenY = cy + s.y / s.z;
            s.z -= 0.022 * factor;
            s.x -= 2.4 * factor;
            if (s.z <= 0.18 || cx + s.x / s.z < -40) {
                resetStar(s, rnd, false);
            }
        }

        for (Asteroid a : asteroids) {
            a.x -= a.speed * factor;
            a.angle += a.rotSpeed * factor;
            if (a.x < -60) {
                a.x = SpaceAdventure.XUPPERBOUND + 60;
            }
        }

        gridScroll = (gridScroll + 0.035 * factor) % 1.0;
    }

    public void draw(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Deep space sky gradient
        GradientPaint gp = new GradientPaint(0, 0, bgTop, 0, SpaceAdventure.YUPPERBOUND, bgBottom);
        g2.setPaint(gp);
        g2.fillRect(0, 0, SpaceAdventure.XUPPERBOUND, SpaceAdventure.YUPPERBOUND);

        // Subtle nebula glow behind planet
        RadialGradientPaint nebula = new RadialGradientPaint(
            new Point2D.Float(planetX - 180, planetY + 60),
            420f,
            new float[] { 0.0f, 1.0f },
            new Color[] { new Color(planetRim.getRed(), planetRim.getGreen(), planetRim.getBlue(), 38), new Color(0, 0, 0, 0) }
        );
        g2.setPaint(nebula);
        g2.fillRect(0, 0, SpaceAdventure.XUPPERBOUND, SpaceAdventure.YUPPERBOUND);

        // 3D Perspective Starfield with depth-scaled streaks
        double cx = SpaceAdventure.XUPPERBOUND * 0.68;
        double cy = SpaceAdventure.YUPPERBOUND * 0.45;
        for (Star3D s : stars) {
            double sx = cx + s.x / s.z;
            double sy = cy + s.y / s.z;
            int alpha = Math.max(40, Math.min(255, (int) (255 * (1.0 - s.z / 4.2))));
            g2.setColor(new Color(s.color.getRed(), s.color.getGreen(), s.color.getBlue(), alpha));
            if (s.z < 1.6) {
                g2.setStroke(new BasicStroke(s.z < 0.8 ? 2.2f : 1.3f));
                g2.drawLine((int) s.prevScreenX, (int) s.prevScreenY, (int) sx, (int) sy);
            } else {
                int sz = s.z < 2.6 ? 2 : 1;
                g2.fillRect((int) sx, (int) sy, sz, sz);
            }
        }
        g2.setStroke(new BasicStroke(1f));

        // 3D Volumetric Planet + Back/Front Tilted Ring
        drawVolumetricPlanet(g2);

        // 3D-shaded distant asteroids
        for (Asteroid a : asteroids) {
            AffineTransform old = g2.getTransform();
            g2.translate(a.x, a.y);
            g2.rotate(a.angle);
            g2.setColor(a.base);
            g2.fillOval(-a.rx, -a.ry, a.rx * 2, a.ry * 2);
            g2.setColor(a.highlight);
            g2.fillOval(-a.rx + 2, -a.ry + 2, a.rx, a.ry);
            g2.setTransform(old);
        }

        // 3D Perspective Trench / Horizon Grid at bottom of space
        drawPerspectiveGrid(g2);
    }

    private void drawVolumetricPlanet(Graphics2D g2) {
        if (hasRing) {
            drawPlanetRingHalf(g2, true);
        }

        // Outer atmospheric halo
        g2.setColor(new Color(planetRim.getRed(), planetRim.getGreen(), planetRim.getBlue(), 32));
        g2.fillOval(planetX - planetRadius - 14, planetY - planetRadius - 14, (planetRadius + 14) * 2, (planetRadius + 14) * 2);

        // 3D Sphere shading via off-center RadialGradientPaint
        RadialGradientPaint sphere = new RadialGradientPaint(
            new Point2D.Float(planetX - planetRadius * 0.35f, planetY - planetRadius * 0.35f),
            planetRadius * 1.45f,
            new float[] { 0.0f, 0.55f, 1.0f },
            new Color[] { planetRim, planetColor, new Color(8, 10, 18) }
        );
        g2.setPaint(sphere);
        g2.fillOval(planetX - planetRadius, planetY - planetRadius, planetRadius * 2, planetRadius * 2);

        if (hasRing) {
            drawPlanetRingHalf(g2, false);
        }
    }

    private void drawPlanetRingHalf(Graphics2D g2, boolean backHalf) {
        AffineTransform old = g2.getTransform();
        g2.translate(planetX, planetY);
        g2.rotate(ringTilt);

        int rw = planetRadius * 2 + 74;
        int rh = 34;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, backHalf ? 0.35f : 0.65f));
        g2.setColor(planetRim);
        g2.setStroke(new BasicStroke(4f));
        if (backHalf) {
            g2.drawArc(-rw / 2, -rh / 2, rw, rh, 0, 180);
        } else {
            g2.drawArc(-rw / 2, -rh / 2, rw, rh, 180, 180);
        }
        g2.setStroke(new BasicStroke(1f));
        g2.setComposite(AlphaComposite.SrcOver);
        g2.setTransform(old);
    }

    private void drawPerspectiveGrid(Graphics2D g2) {
        int horizonY = SpaceAdventure.YUPPERBOUND - 135;
        int bottomY = SpaceAdventure.YUPPERBOUND;
        int vanishX = (int) (SpaceAdventure.XUPPERBOUND * 0.68);

        g2.setColor(new Color(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue(), 42));
        // Converging 3D depth rays
        for (int i = -10; i <= 10; i++) {
            int bx = vanishX + i * 165;
            g2.drawLine(vanishX, horizonY, bx, bottomY);
        }

        // Exponentially spaced horizontal depth lines scrolling toward viewer
        for (int i = 0; i < 8; i++) {
            double t = (i + gridScroll) / 8.0;
            double persp = t * t;
            int y = horizonY + (int) (persp * (bottomY - horizonY));
            int alpha = (int) (20 + persp * 55);
            g2.setColor(new Color(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue(), alpha));
            g2.drawLine(0, y, SpaceAdventure.XUPPERBOUND, y);
        }
    }
}
