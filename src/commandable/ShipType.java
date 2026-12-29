package commandable;

import java.awt.Color;

/**
 * Playable Rebel Alliance ships with distinct stats, laser colors, and special abilities.
 */
public enum ShipType {
    MILLENNIUM_FALCON(
        "Millennium Falcon",
        "falcon",
        3,
        9,
        6,
        200,
        7000,
        new Color(120, 225, 255),
        new Color(45, 145, 255),
        "Balanced freighter • Quad lasers",
        "Deflector Pulse: Shield + clears enemy lasers"
    ),
    X_WING(
        "X-Wing Starfighter",
        "xwing",
        3,
        11,
        5,
        220,
        6000,
        new Color(255, 110, 90),
        new Color(220, 35, 35),
        "Twin-laser striker • High firepower",
        "Proton Torpedo: Piercing twin heavy bolts"
    ),
    A_WING(
        "A-Wing Interceptor",
        "awing",
        3,
        14,
        4,
        115,
        5500,
        new Color(140, 255, 175),
        new Color(45, 200, 110),
        "Ultra-fast • Rapid-fire cannons",
        "Hyper-Burst: 5-way spread + speed surge"
    );

    public final String displayName;
    public final String spriteKey;
    public final int spriteScale;
    public final int speed;
    public final int maxLife;
    public final int fireCooldownMs;
    public final int specialCooldownMs;
    public final Color laserCore;
    public final Color laserGlow;
    public final String playstyleDesc;
    public final String specialDesc;

    ShipType(String displayName, String spriteKey, int spriteScale, int speed, int maxLife,
             int fireCooldownMs, int specialCooldownMs, Color laserCore, Color laserGlow,
             String playstyleDesc, String specialDesc) {
        this.displayName = displayName;
        this.spriteKey = spriteKey;
        this.spriteScale = spriteScale;
        this.speed = speed;
        this.maxLife = maxLife;
        this.fireCooldownMs = fireCooldownMs;
        this.specialCooldownMs = specialCooldownMs;
        this.laserCore = laserCore;
        this.laserGlow = laserGlow;
        this.playstyleDesc = playstyleDesc;
        this.specialDesc = specialDesc;
    }
}
