package by.RIP.skill;

import java.util.EnumMap;
import java.util.Map;

/**
 * Tracks active timed buffs. Ticks once per in-game minute
 * (GamePanel wires it next to weather/stats ticks). Re-activating
 * a running buff refreshes its full duration.
 */
public class BuffManager {

    private final Map<Buff, Integer> minutesLeft = new EnumMap<>(Buff.class);

    public void activate(Buff buff) {
        minutesLeft.put(buff, buff.defaultMinutes);
    }

    /** Called once per in-game minute. */
    public void minuteTick() {
        minutesLeft.replaceAll((buff, m) -> m - 1);
        minutesLeft.values().removeIf(m -> m <= 0);
    }

    public boolean isActive(Buff buff) {
        return minutesLeft.containsKey(buff);
    }

    public int minutesLeft(Buff buff) {
        return minutesLeft.getOrDefault(buff, 0);
    }

    // --------------------------- effects ---------------------------

    /** Multiplier on the wait before a bite (lower = faster). */
    public double biteDelayMult() {
        return isActive(Buff.FISH_FRENZY) ? 0.5 : 1.0;
    }

    /** Multiplier on non-common spawn weight. */
    public double luckMult() {
        return isActive(Buff.GOLDEN_HOUR) ? 1.5 : 1.0;
    }

    /** True while casts are free. */
    public boolean freeCasts() {
        return isActive(Buff.SECOND_WIND);
    }
}
