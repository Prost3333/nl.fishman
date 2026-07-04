package by.RIP.fishing;

import java.awt.Color;

/**
 * Fish rarity. Holds everything rarity-driven in one place:
 * spawn weight, minigame difficulty (hits to land / escape time), XP.
 */
public enum Rarity {
    //          label        color                  spawn  hits  escape  xp
    COMMON   ("Common",    new Color(200, 200, 200), 100,   3,    600,    10),
    RARE     ("Rare",      new Color( 80, 160, 255),  28,   4,    660,    35),
    EPIC     ("Epic",      new Color(190,  90, 255),   8,   5,    720,    90),
    LEGENDARY("Legendary", new Color(255, 180,  40),   2,   6,    780,   260);

    public final String label;
    public final Color color;
    /** Base weight in the spawn lottery before time/weather/bait modifiers. */
    public final int spawnWeight;
    /** Successful reel hits required to land the fish. */
    public final int hitsToLand;
    /** Frames (60/s) before the hooked fish escapes. */
    public final int escapeFrames;
    public final int baseXp;

    Rarity(String label, Color color, int spawnWeight, int hitsToLand, int escapeFrames, int baseXp) {
        this.label = label;
        this.color = color;
        this.spawnWeight = spawnWeight;
        this.hitsToLand = hitsToLand;
        this.escapeFrames = escapeFrames;
        this.baseXp = baseXp;
    }
}
