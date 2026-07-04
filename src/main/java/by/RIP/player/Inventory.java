package by.RIP.player;

import by.RIP.fishing.Bait;
import by.RIP.fishing.CaughtFish;
import by.RIP.fishing.FishingRod;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Everything the player carries: caught fish (limited — forces shop trips,
 * the core gameplay loop), bait counts, owned rods and the equipped rod/bait.
 */
public class Inventory {

    public static final int FISH_CAPACITY = 20;

    private final List<CaughtFish> fish = new ArrayList<>();
    private final Map<Bait, Integer> baitCounts = new EnumMap<>(Bait.class);
    private final Set<FishingRod> ownedRods = EnumSet.of(FishingRod.OLD_ROD);

    private FishingRod equippedRod = FishingRod.OLD_ROD;
    private Bait activeBait = Bait.NONE;
    /** Extra slots from the Deep Pockets skill. */
    private int extraCapacity = 0;

    public int capacity() {
        return FISH_CAPACITY + extraCapacity;
    }

    public void setExtraCapacity(int extraCapacity) {
        this.extraCapacity = extraCapacity;
    }

    public boolean isFull() {
        return fish.size() >= capacity();
    }

    public boolean addFish(CaughtFish f) {
        if (isFull()) return false;
        fish.add(f);
        return true;
    }

    public List<CaughtFish> getFish() {
        return fish;
    }

    public int totalFishValue() {
        return fish.stream().mapToInt(CaughtFish::price).sum();
    }

    /** Sells everything, returns the payout. */
    public int sellAllFish() {
        int total = totalFishValue();
        fish.clear();
        return total;
    }

    // ----------------------------- bait -----------------------------

    public int baitCount(Bait bait) {
        return baitCounts.getOrDefault(bait, 0);
    }

    public void addBait(Bait bait, int amount) {
        baitCounts.merge(bait, amount, Integer::sum);
    }

    public Bait getActiveBait() {
        return activeBait;
    }

    /**
     * Consumes one unit of the active bait for a cast.
     * @return the bait actually used (falls back to NONE when out).
     */
    public Bait consumeActiveBait() {
        if (activeBait == Bait.NONE || baitCount(activeBait) <= 0) {
            activeBait = Bait.NONE;
            return Bait.NONE;
        }
        baitCounts.merge(activeBait, -1, Integer::sum);
        Bait used = activeBait;
        if (baitCount(activeBait) <= 0) activeBait = Bait.NONE;
        return used;
    }

    /** Cycles active bait through NONE -> each owned bait -> NONE. */
    public Bait cycleBait() {
        Bait[] values = Bait.values();
        int start = activeBait.ordinal();
        for (int i = 1; i <= values.length; i++) {
            Bait candidate = values[(start + i) % values.length];
            if (candidate == Bait.NONE || baitCount(candidate) > 0) {
                activeBait = candidate;
                return activeBait;
            }
        }
        activeBait = Bait.NONE;
        return activeBait;
    }

    // ----------------------------- rods -----------------------------

    public boolean ownsRod(FishingRod rod) {
        return ownedRods.contains(rod);
    }

    public void addRod(FishingRod rod) {
        ownedRods.add(rod);
        equippedRod = rod; // buying a rod equips it: always an upgrade
    }

    public FishingRod getEquippedRod() {
        return equippedRod;
    }
}
