package by.RIP.skill;

import by.RIP.player.PlayerStats;
import by.RIP.tryer.GamePanel;

import java.util.EnumMap;
import java.util.Map;

/**
 * Player skill levels + the effect math in one place. Systems that care
 * about a skill (FishingMinigame, Shop, PlayerStats) read the accessors
 * instead of poking skill levels directly, so tuning lives here.
 */
public class SkillTree {

    private final GamePanel gp;
    private final Map<Skill, Integer> levels = new EnumMap<>(Skill.class);

    public SkillTree(GamePanel gp) {
        this.gp = gp;
    }

    public int levelOf(Skill s) {
        return levels.getOrDefault(s, 0);
    }

    /**
     * Spends one skill point on the given skill.
     * Instant effects (max energy, bag size) are applied immediately;
     * everything else is read live through the accessors below.
     */
    public boolean upgrade(Skill s) {
        if (levelOf(s) >= Skill.MAX_LEVEL) {
            gp.ui.showMessage(s.label + " is already at max level.");
            return false;
        }
        if (!gp.stats.spendSkillPoint()) {
            gp.ui.showMessage("No skill points. Level up to earn more!");
            return false;
        }
        levels.merge(s, 1, Integer::sum);

        switch (s) {
            case ENDURANCE -> gp.stats.increaseMaxEnergy(15);
            case DEEP_POCKETS -> gp.inventory.setExtraCapacity(capacityBonus());
            default -> { }
        }

        gp.ui.showMessage(s.label + " is now level " + levelOf(s) + "!");
        return true;
    }

    // --------------------------- effects ---------------------------

    /** Extra frames added to the rod's "!" bite window. */
    public int biteWindowBonus() {
        return levelOf(Skill.QUICK_HANDS) * 10;
    }

    /** Added to the reeling green-zone width. */
    public double zoneBonus() {
        return levelOf(Skill.STEADY_REEL) * 0.02;
    }

    /** Multiplier on the hooked fish's escape timer. */
    public double escapeTimeMult() {
        return 1.0 + levelOf(Skill.STRONG_LINE) * 0.15;
    }

    /** Multiplier on non-common spawn weight (stacks with rod/bait/buffs). */
    public double luckMult() {
        return 1.0 + levelOf(Skill.FISH_WHISPERER) * 0.15;
    }

    /** Multiplier on fish sell prices. */
    public double sellMult() {
        return 1.0 + levelOf(Skill.HAGGLER) * 0.10;
    }

    /** Extra fish bag slots. */
    public int capacityBonus() {
        return levelOf(Skill.DEEP_POCKETS) * 4;
    }

    /** Energy cost of one cast after Light Casts. */
    public int castCost() {
        return Math.max(1, PlayerStats.CAST_ENERGY_COST - levelOf(Skill.LIGHT_CASTS));
    }

    /** In-game minutes between energy regen ticks after Fast Recovery. */
    public int regenIntervalMinutes() {
        return Math.max(5, PlayerStats.REGEN_INTERVAL_MINUTES - levelOf(Skill.FAST_RECOVERY) * 5);
    }
}
