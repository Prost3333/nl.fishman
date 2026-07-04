package by.RIP.skill;

/**
 * Passive skills, bought with skill points (one point per level-up).
 * Three branches x three skills x three levels = 27 points to max out,
 * so build choices stay meaningful for a long run.
 *
 * Effects are read through SkillTree accessors; this enum is pure data.
 */
public enum Skill {
    // ------------------------- ROD MASTERY -------------------------
    QUICK_HANDS   ("Quick Hands",    Branch.ROD_MASTERY, "Bite window stays open longer (+10 frames per level)"),
    STEADY_REEL   ("Steady Reel",    Branch.ROD_MASTERY, "Wider green zone while reeling (+2% per level)"),
    STRONG_LINE   ("Strong Line",    Branch.ROD_MASTERY, "Hooked fish take longer to escape (+15% per level)"),
    // --------------------------- FORTUNE ---------------------------
    FISH_WHISPERER("Fish Whisperer", Branch.FORTUNE,     "Rare fish bite more often (+15% per level)"),
    HAGGLER       ("Haggler",        Branch.FORTUNE,     "Fish sell for more coins (+10% per level)"),
    DEEP_POCKETS  ("Deep Pockets",   Branch.FORTUNE,     "Bigger fish bag (+4 slots per level)"),
    // --------------------------- VITALITY --------------------------
    ENDURANCE     ("Endurance",      Branch.VITALITY,    "More max energy (+15 per level)"),
    LIGHT_CASTS   ("Light Casts",    Branch.VITALITY,    "Casting costs less energy (-1 per level)"),
    FAST_RECOVERY ("Fast Recovery",  Branch.VITALITY,    "Energy regenerates faster (-5 min per level)");

    public static final int MAX_LEVEL = 3;

    public enum Branch {
        ROD_MASTERY("Rod Mastery"),
        FORTUNE    ("Fortune"),
        VITALITY   ("Vitality");

        public final String label;

        Branch(String label) {
            this.label = label;
        }
    }

    public final String label;
    public final Branch branch;
    public final String description;

    Skill(String label, Branch branch, String description) {
        this.label = label;
        this.branch = branch;
        this.description = description;
    }
}
