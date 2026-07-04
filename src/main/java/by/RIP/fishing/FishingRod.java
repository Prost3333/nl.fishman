package by.RIP.fishing;

/**
 * Rod tiers. Each tier is strictly better: longer bite window (easier hook),
 * wider hit zone (easier reeling), more luck (rarer fish), bigger fish.
 * Unlocked in the shop once the player reaches the required level.
 */
public enum FishingRod {
    //          label          lvl  cost   bite   zone    luck  weight
    OLD_ROD   ("Old Rod",       1,     0,   45,   0.00,   1.0,  1.0),
    BIRCH_ROD ("Birch Rod",     3,   300,   55,   0.03,   1.3,  1.1),
    CARBON_ROD("Carbon Rod",    6,  1500,   65,   0.06,   1.7,  1.25),
    MASTER_ROD("Master Rod",   10,  6000,   80,   0.10,   2.3,  1.5);

    public final String label;
    public final int requiredLevel;
    public final int cost;
    /** Frames the "!" bite window stays open. */
    public final int biteWindowFrames;
    /** Added to the behavior's green-zone width in the reeling minigame. */
    public final double zoneBonus;
    /** Multiplies spawn weight of non-common fish. */
    public final double luck;
    /** Multiplies the rolled fish weight. */
    public final double weightBonus;

    FishingRod(String label, int requiredLevel, int cost, int biteWindowFrames,
               double zoneBonus, double luck, double weightBonus) {
        this.label = label;
        this.requiredLevel = requiredLevel;
        this.cost = cost;
        this.biteWindowFrames = biteWindowFrames;
        this.zoneBonus = zoneBonus;
        this.luck = luck;
        this.weightBonus = weightBonus;
    }
}
