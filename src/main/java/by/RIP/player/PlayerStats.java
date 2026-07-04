package by.RIP.player;

import by.RIP.fishing.Rarity;

import java.util.EnumMap;
import java.util.Map;

/**
 * RPG progression: level/XP, money, energy, lifetime counters.
 *
 * XP curve: xpToNext = 50 + level^2 * 25 — early levels come fast
 * (hooks the player), later ones need the better rods to farm rares.
 * Each level-up raises max energy so longer sessions unlock naturally.
 */
public class PlayerStats {

    public static final int CAST_ENERGY_COST = 5;
    /** Energy regenerated every N in-game minutes. */
    public static final int REGEN_INTERVAL_MINUTES = 20;

    private int level = 1;
    private int xp = 0;
    private int money = 50;
    private int energy = 100;
    private int maxEnergy = 100;
    private int skillPoints = 0;

    private int totalCaught = 0;
    private int totalEarned = 0;
    private final Map<Rarity, Integer> caughtByRarity = new EnumMap<>(Rarity.class);

    private int minutesSinceRegen = 0;

    /** @return true if this catch caused a level-up (caller shows the message). */
    public boolean addXp(int amount) {
        xp += amount;
        boolean leveled = false;
        while (xp >= xpToNextLevel()) {
            xp -= xpToNextLevel();
            level++;
            maxEnergy += 5;
            energy = maxEnergy; // level-up fully restores energy
            skillPoints++;      // spent in the skill tree (K)
            leveled = true;
        }
        return leveled;
    }

    public int xpToNextLevel() {
        return 50 + level * level * 25;
    }

    /** @param cost effective cost after skills/buffs (see SkillTree.castCost). */
    public boolean canCast(int cost) {
        return energy >= cost;
    }

    public void payCastEnergy(int cost) {
        energy = Math.max(0, energy - cost);
    }

    /**
     * Called once per in-game minute.
     * @param regenInterval minutes between regen ticks (skills shorten it).
     */
    public void minuteTick(int regenInterval) {
        minutesSinceRegen++;
        if (minutesSinceRegen >= regenInterval) {
            minutesSinceRegen = 0;
            energy = Math.min(maxEnergy, energy + 1);
        }
    }

    /** Endurance skill: permanent max-energy boost, granted instantly. */
    public void increaseMaxEnergy(int amount) {
        maxEnergy += amount;
        energy = Math.min(maxEnergy, energy + amount);
    }

    public boolean spendSkillPoint() {
        if (skillPoints <= 0) return false;
        skillPoints--;
        return true;
    }

    public void registerCatch(Rarity rarity) {
        totalCaught++;
        caughtByRarity.merge(rarity, 1, Integer::sum);
    }

    public void earn(int amount) {
        money += amount;
        totalEarned += amount;
    }

    public boolean spend(int amount) {
        if (money < amount) return false;
        money -= amount;
        return true;
    }

    public int getLevel() { return level; }
    public int getSkillPoints() { return skillPoints; }
    public int getXp() { return xp; }
    public int getMoney() { return money; }
    public int getEnergy() { return energy; }
    public int getMaxEnergy() { return maxEnergy; }
    public int getTotalCaught() { return totalCaught; }
    public int getTotalEarned() { return totalEarned; }

    public int getCaught(Rarity rarity) {
        return caughtByRarity.getOrDefault(rarity, 0);
    }
}
