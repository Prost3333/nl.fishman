package by.RIP.fishing;

import by.RIP.game.TimeOfDay;
import by.RIP.game.Weather;

/**
 * Immutable design data for one fish species.
 * preferredTime / preferredWeather may be null = "no preference".
 * When the current conditions match a preference the species becomes
 * much more likely to bite (see FishSpeciesRegistry).
 */
public record FishSpecies(
        String name,
        Rarity rarity,
        Biome biome,
        float minWeight,
        float maxWeight,
        int basePrice,
        TimeOfDay preferredTime,
        Weather preferredWeather,
        Behavior behavior,
        boolean secret // hidden as "???" in messages until first caught
) {
}
