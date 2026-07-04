package by.RIP.skill;

/**
 * Temporary buffs, measured in in-game minutes (1 real second = 1 minute).
 * Sources: shop consumables and pickups found while exploring the map.
 */
public enum Buff {
    FISH_FRENZY ("Fish Frenzy",  "Fish bite twice as fast",   60),
    GOLDEN_HOUR ("Golden Hour",  "+50% rare fish chance",     60),
    SECOND_WIND ("Second Wind",  "Casting costs no energy",   30);

    public final String label;
    public final String description;
    public final int defaultMinutes;

    Buff(String label, String description, int defaultMinutes) {
        this.label = label;
        this.description = description;
        this.defaultMinutes = defaultMinutes;
    }
}
