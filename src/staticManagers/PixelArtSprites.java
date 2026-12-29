package staticManagers;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Generates crisp 16-bit pixel-art sprites from character matrices.
 */
public class PixelArtSprites {
    private static final Map<String, BufferedImage> cache = new HashMap<>();

    private static final Map<Character, Color> PALETTE = new HashMap<>();
    static {
        PALETTE.put('.', null); // transparent
        // Grays / Hulls
        PALETTE.put('W', new Color(240, 244, 248)); // White highlight
        PALETTE.put('L', new Color(195, 203, 212)); // Light gray
        PALETTE.put('G', new Color(135, 144, 156)); // Mid gray
        PALETTE.put('D', new Color(74, 82, 94));    // Dark gray
        PALETTE.put('K', new Color(32, 36, 44));    // Charcoal / outline
        // Rebel Accents
        PALETTE.put('R', new Color(225, 55, 55));   // Rebel red
        PALETTE.put('r', new Color(155, 30, 35));   // Dark red
        PALETTE.put('O', new Color(255, 155, 45));  // Orange
        PALETTE.put('Y', new Color(255, 225, 85));  // Yellow
        // Cockpit / Thrusters / Shields
        PALETTE.put('C', new Color(95, 225, 255));  // Cyan glow
        PALETTE.put('B', new Color(45, 135, 235));  // Blue
        PALETTE.put('b', new Color(25, 75, 155));   // Dark blue
        // Empire / TIE Accents
        PALETTE.put('E', new Color(55, 235, 95));   // TIE green
        PALETTE.put('P', new Color(165, 85, 245));  // Purple / Vader energy
        PALETTE.put('M', new Color(255, 210, 65));  // Gold
    }

    public static BufferedImage get(String key, int scale) {
        String cacheKey = key + "_" + scale;
        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }
        String[] pattern = getPattern(key);
        if (pattern == null) {
            return null;
        }
        BufferedImage img = render(pattern, scale);
        cache.put(cacheKey, img);
        return img;
    }

    public static BufferedImage getWhiteFlash(String key, int scale) {
        String cacheKey = key + "_flash_" + scale;
        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }
        BufferedImage src = get(key, scale);
        if (src == null) return null;
        BufferedImage flash = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                if ((argb >>> 24) > 0) {
                    flash.setRGB(x, y, 0xFFFFFFFF);
                }
            }
        }
        cache.put(cacheKey, flash);
        return flash;
    }

    private static BufferedImage render(String[] rows, int scale) {
        int h = rows.length;
        int w = rows[0].length();
        BufferedImage img = new BufferedImage(w * scale, h * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        for (int y = 0; y < h; y++) {
            String row = rows[y];
            for (int x = 0; x < w; x++) {
                Color c = PALETTE.get(row.charAt(x));
                if (c != null) {
                    g.setColor(c);
                    g.fillRect(x * scale, y * scale, scale, scale);
                }
            }
        }
        g.dispose();
        return img;
    }

    private static String[] getPattern(String key) {
        switch (key) {
            case "falcon":
                return new String[] {
                    "......KKKKKK............",
                    "....KKLLLLLLKK..........",
                    "...KLLWWLLWWLLKK........",
                    "..KLLGLLLLLLGLLLKKKK....",
                    ".KCLGGGGGGGGGGGGLLLLKK..",
                    "KCCLGGRRGGLLGGLLGGGGLLKK",
                    "KCCLGLLLLGGGGGGLLLLLLLLK",
                    ".KLLGGGGDDKKKKDDGGGGGG..",
                    "KCCLGLLLLGGGGGGLLLLLLLLK",
                    "KCCLGGRRGGLLGGLLGGGGLLKK",
                    ".KCLGGGGGGGGGGGGLLLLKK..",
                    "..KLLGLLLLLLGLLLKKKK....",
                    "...KLLWWLLWWLLKK..KCCK..",
                    "....KKLLLLLLKK.....KK...",
                    "......KKKKKK............"
                };
            case "xwing":
                return new String[] {
                    "KKKKKK..................",
                    "KRRRRKKKK...............",
                    "..KKGGGGKK..............",
                    "...KLLLLLLKKKK..........",
                    "..KCCLLWWLLLLLKKKK......",
                    ".KCCLLGGGGGGCCCCCCKKKK..",
                    "KCCWWLLLLLLGGGGGGGGLLLKK",
                    ".KCCLLGGGGGGCCCCCCKKKK..",
                    "..KCCLLWWLLLLLKKKK......",
                    "...KLLLLLLKKKK..........",
                    "..KKGGGGKK..............",
                    "KRRRRKKKK...............",
                    "KKKKKK.................."
                };
            case "awing":
                return new String[] {
                    "KK......................",
                    "KRRKK...................",
                    ".KLLKK..................",
                    "KCCLLLKKKK..............",
                    "KCCRRRLLLLKKKK..........",
                    ".KLLWWGGCCCCCCKKKK......",
                    ".KLLWWLLLLGGGGLLLLKKKK..",
                    ".KLLWWGGCCCCCCKKKK......",
                    "KCCRRRLLLLKKKK..........",
                    "KCCLLLKKKK..............",
                    ".KLLKK..................",
                    "KRRKK...................",
                    "KK......................"
                };
            case "tie_fighter":
                return new String[] {
                    "....KKKKKKKK....",
                    "...KDDDDDDDDK...",
                    "...KDGGGGGGDK...",
                    "....KKGGGGKK....",
                    "......KGGK......",
                    "...KKKLLLLKKK...",
                    "..KLLGCCCCGLLK..",
                    "..KGGGCCECGGGK..",
                    "..KLLGCCCCGLLK..",
                    "...KKKLLLLKKK...",
                    "......KGGK......",
                    "....KKGGGGKK....",
                    "...KDGGGGGGDK...",
                    "...KDDDDDDDDK...",
                    "....KKKKKKKK...."
                };
            case "tie_interceptor":
                return new String[] {
                    "..KKKK....KKKK..",
                    ".KDDDDK..KDDDDK.",
                    "KDDGGDK..KDGGDDK",
                    ".KDDGGKKKKGGDDK.",
                    "...KKGLLLLGKK...",
                    "..KLLGEEEEGLLK..",
                    ".KGGGCCEECCGGGK.",
                    "..KLLGEEEEGLLK..",
                    "...KKGLLLLGKK...",
                    ".KDDGGKKKKGGDDK.",
                    "KDDGGDK..KDGGDDK",
                    ".KDDDDK..KDDDDK.",
                    "..KKKK....KKKK.."
                };
            case "star_destroyer":
                return new String[] {
                    "................KKKKKKKKKKKK....",
                    "..............KKLLLLLLLLLLLLK...",
                    "............KKLLGGGGGGGGGGDDK...",
                    "..........KKLLGGGGDDDDGGGGDDK...",
                    "........KKLLGGGGGGGGGGGGGGDDK...",
                    "......KKLLGGGGGGDDDDLLDDDDGGK...",
                    "....KKWWLLLLGGGGGGGGGGGGGGEEKK..",
                    "..KKWWWWLLLLLLGGGGDDDDGGGGKKKK..",
                    "KKWWWWWWLLLLLLLLGGGGGGGGGGCCCK..",
                    "..KKWWWWLLLLLLGGGGDDDDGGGGKKKK..",
                    "....KKWWLLLLGGGGGGGGGGGGGGEEKK..",
                    "......KKLLGGGGGGDDDDLLDDDDGGK...",
                    "........KKLLGGGGGGGGGGGGGGDDK...",
                    "..........KKLLGGGGDDDDGGGGDDK...",
                    "............KKLLGGGGGGGGGGDDK...",
                    "..............KKLLLLLLLLLLLLK...",
                    "................KKKKKKKKKKKK...."
                };
            case "boss_vader":
                return new String[] {
                    "....KKKKKKKKKKK.....",
                    "..KKDDDDDDDDDDDK....",
                    ".KDDGGGGGGGGGGDDK...",
                    ".KDDGDDDDDDDDGDDK...",
                    "..KKDGGKKKKGGDKK....",
                    "....KGGKPPKGGK......",
                    "..KKLLLLPPPLLLLKK...",
                    ".KLLGGPRRRRPPGGLLK..",
                    "KGGGCCRRRRRRCCGGGK..",
                    ".KLLGGPRRRRPPGGLLK..",
                    "..KKLLLLPPPLLLLKK...",
                    "....KGGKPPKGGK......",
                    "..KKDGGKKKKGGDKK....",
                    ".KDDGDDDDDDDDGDDK...",
                    ".KDDGGGGGGGGGGDDK...",
                    "..KKDDDDDDDDDDDK....",
                    "....KKKKKKKKKKK....."
                };
            case "death_star":
                return new String[] {
                    "........KKKKKKKK........",
                    "......KKLLLLLLLLKK......",
                    "....KKLLGGGGGGGGLLKK....",
                    "...KLLGGDDEEEEGGGGLLK...",
                    "..KLLGGDEEEEEEEGGGGLLK..",
                    ".KLLGGDEEEWWWWEEGGGGLLK.",
                    ".KLGGGDEEEWWWWEEGGGGGLK.",
                    "KLLGGGGDEEEEEEEGGGGGGLLK",
                    "KLLGGGGGGDEEEEGGGGGGGLLK",
                    "KLGGGGGGGGGGGGGGGGGGGGLK",
                    "KLGGDDDDDDDDDDDDDDDDGGLK",
                    "KKKKKKKKKKKKKKKKKKKKKKKK",
                    "KLGGDDDDDDDDDDDDDDDDGGLK",
                    "KLGGGGGGGGGGGGGGGGGGGGLK",
                    "KLLGGGGGGGGGGGGGGGGGGLLK",
                    "KLLGGGGGGGGDDGGGGGGGGLLK",
                    ".KLGGGGGGGDDDDGGGGGGGLK.",
                    ".KLLGGGGGGGGGGGGGGGGLLK.",
                    "..KLLGGGGGGGGGGGGGGLLK..",
                    "...KLLGGGGGGGGGGGGLLK...",
                    "....KKLLGGGGGGGGLLKK....",
                    "......KKLLLLLLLLKK......",
                    "........KKKKKKKK........"
                };
            case "powerup_life":
                return new String[] {
                    "..KKKK..KKKK..",
                    ".KRRRRKKRRRRK.",
                    "KRRWWRRRRRRRRK",
                    "KRRWRRRRRRRRRK",
                    "KRRRRRRRRRRRRK",
                    ".KRRRRRRRRRRK.",
                    "..KRRRRRRRRK..",
                    "...KRRRRRRK...",
                    "....KRRRRK....",
                    ".....KRRK.....",
                    "......KK......"
                };
            case "powerup_cloak":
                return new String[] {
                    "....KKKKKK....",
                    "..KKCCCCCCKK..",
                    ".KCCWWWWWWCCK.",
                    "KCCWWBBBBWWCCK",
                    "KCCWBBBBBBWCCK",
                    "KCCWBBBBBBWCCK",
                    "KCCWWBBBBWWCCK",
                    ".KCCWWWWWWCCK.",
                    "..KKCCCCCCKK..",
                    "....KKKKKK...."
                };
            case "powerup_rapid":
                return new String[] {
                    ".....KKKK.....",
                    "....KYYYYK....",
                    "...KYYWWYYK...",
                    "..KYYWOOYYK...",
                    ".KYYOOOOYYK...",
                    "KYYOOOOOOYYK..",
                    "..KKKOOYYKK...",
                    "....KYYK......",
                    "...KYYK.......",
                    "..KKK........."
                };
            default:
                return null;
        }
    }
}
