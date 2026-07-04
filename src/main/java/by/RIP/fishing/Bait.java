package by.RIP.fishing;

/**
 * Consumable bait. biteSpeed shortens the wait before a bite,
 * attraction boosts non-common spawn weights. One unit per cast.
 */
public enum Bait {
    //            label           cost/pack  pack  biteSpeed  attraction
    NONE        ("No Bait",            0,     0,     1.00,      1.0),
    CORN        ("Corn",              30,     5,     0.85,      1.1),
    WORM        ("Worm",              50,     5,     0.70,      1.2),
    SPINNER     ("Spinner",          120,     3,     0.80,      1.5),
    NIGHTCRAWLER("Nightcrawler",     200,     3,     0.60,      1.8);

    public final String label;
    public final int packCost;
    public final int packSize;
    /** Multiplier on bite delay (lower = faster bites). */
    public final double biteSpeed;
    /** Multiplier on non-common spawn weight. */
    public final double attraction;

    Bait(String label, int packCost, int packSize, double biteSpeed, double attraction) {
        this.label = label;
        this.packCost = packCost;
        this.packSize = packSize;
        this.biteSpeed = biteSpeed;
        this.attraction = attraction;
    }
}
