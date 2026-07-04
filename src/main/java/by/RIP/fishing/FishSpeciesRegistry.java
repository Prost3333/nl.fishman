package by.RIP.fishing;

import by.RIP.game.TimeOfDay;
import by.RIP.game.Weather;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * All fish species in the game, defined as data. Replaces the old
 * serialized Fish.txt + repository/service stack: species are game design
 * data, not user state, so they live in code where they are reviewable.
 *
 * Spawn algorithm (roll): every species of the current biome enters a
 * lottery with weight = rarity.spawnWeight, multiplied when the current
 * time of day / weather matches the species preference, multiplied by rod
 * luck and bait attraction for non-common fish. Matching conditions is the
 * core "come back at night / wait for a storm" hook of the game.
 */
public final class FishSpeciesRegistry {

    private static final List<FishSpecies> ALL = new ArrayList<>();

    private static final double TIME_MATCH_BONUS = 2.5;
    private static final double WEATHER_MATCH_BONUS = 2.5;

    static {
        // ------------------------- LAKE: COMMON -------------------------
        add("Roach",        Rarity.COMMON, Biome.LAKE, 0.1f, 0.9f,   8,  null,              null,           Behavior.CALM);
        add("Perch",        Rarity.COMMON, Biome.LAKE, 0.2f, 1.5f,  10,  TimeOfDay.MORNING, null,           Behavior.AGGRESSIVE);
        add("Crucian Carp", Rarity.COMMON, Biome.LAKE, 0.2f, 1.8f,  10,  TimeOfDay.MORNING, null,           Behavior.SLUGGISH);
        add("Bleak",        Rarity.COMMON, Biome.LAKE, 0.05f, 0.3f,  5,  TimeOfDay.DAY,     Weather.SUNNY,  Behavior.CALM);
        add("Beloglazka",   Rarity.COMMON, Biome.LAKE, 0.2f, 1.0f,   9,  TimeOfDay.EVENING, Weather.CLOUDY, Behavior.CALM);
        add("Ruffe",        Rarity.COMMON, Biome.LAKE, 0.1f, 0.4f,   6,  TimeOfDay.NIGHT,   null,           Behavior.ERRATIC);
        add("Gudgeon",      Rarity.COMMON, Biome.LAKE, 0.05f, 0.2f,  5,  TimeOfDay.DAY,     null,           Behavior.CALM);
        add("Bream",        Rarity.COMMON, Biome.LAKE, 0.5f, 3.0f,  14,  TimeOfDay.EVENING, Weather.RAIN,   Behavior.SLUGGISH);

        // -------------------------- LAKE: RARE --------------------------
        add("Tench",        Rarity.RARE, Biome.LAKE, 0.5f, 2.5f,  35,  TimeOfDay.MORNING, Weather.FOG,    Behavior.SLUGGISH);
        add("Ide",          Rarity.RARE, Biome.LAKE, 0.8f, 3.5f,  40,  TimeOfDay.EVENING, null,           Behavior.CALM);
        add("Carp",         Rarity.RARE, Biome.LAKE, 1.5f, 9.0f,  55,  TimeOfDay.DAY,     Weather.CLOUDY, Behavior.SLUGGISH);
        add("Pike",         Rarity.RARE, Biome.LAKE, 1.0f, 8.0f,  60,  TimeOfDay.MORNING, Weather.RAIN,   Behavior.AGGRESSIVE);
        add("Zander",       Rarity.RARE, Biome.LAKE, 1.0f, 6.0f,  60,  TimeOfDay.NIGHT,   null,           Behavior.AGGRESSIVE);
        add("Eel",          Rarity.RARE, Biome.LAKE, 0.5f, 2.5f,  50,  TimeOfDay.NIGHT,   Weather.RAIN,   Behavior.ERRATIC);
        add("Burbot",       Rarity.RARE, Biome.LAKE, 0.8f, 4.0f,  55,  TimeOfDay.NIGHT,   Weather.FOG,    Behavior.SLUGGISH);

        // -------------------------- LAKE: EPIC --------------------------
        add("Catfish",      Rarity.EPIC, Biome.LAKE,  5.0f, 40.0f, 180, TimeOfDay.NIGHT,   null,           Behavior.SLUGGISH);
        add("Golden Carp",  Rarity.EPIC, Biome.LAKE,  2.0f, 10.0f, 220, TimeOfDay.DAY,     Weather.SUNNY,  Behavior.CALM);
        add("Sterlet",      Rarity.EPIC, Biome.LAKE,  1.5f, 8.0f,  200, TimeOfDay.EVENING, Weather.CLOUDY, Behavior.ERRATIC);
        add("Taimen",       Rarity.EPIC, Biome.LAKE,  4.0f, 25.0f, 240, TimeOfDay.MORNING, Weather.RAIN,   Behavior.AGGRESSIVE);

        // ----------------------- LAKE: LEGENDARY ------------------------
        add("Tsar Sturgeon", Rarity.LEGENDARY, Biome.LAKE, 10.0f, 80.0f, 800, null,            Weather.STORM, Behavior.SLUGGISH);
        add("Golden Koi",    Rarity.LEGENDARY, Biome.LAKE,  1.0f,  5.0f, 900, TimeOfDay.DAY,   Weather.SUNNY, Behavior.CALM);
        add("Moonfish",      Rarity.LEGENDARY, Biome.LAKE,  2.0f, 12.0f, 850, TimeOfDay.NIGHT, Weather.FOG,   Behavior.ERRATIC);
        addSecret("Ghost Pike", Rarity.LEGENDARY, Biome.LAKE, 3.0f, 15.0f, 1200, TimeOfDay.NIGHT, Weather.STORM, Behavior.AGGRESSIVE);

        // ------------------- RIVER: the eastern river --------------------
        add("Grayling",  Rarity.COMMON,    Biome.RIVER, 0.2f, 1.2f,  12,  TimeOfDay.MORNING, null,          Behavior.ERRATIC);
        add("Chub",      Rarity.COMMON,    Biome.RIVER, 0.3f, 2.0f,  11,  TimeOfDay.DAY,     null,          Behavior.CALM);
        add("Dace",      Rarity.COMMON,    Biome.RIVER, 0.1f, 0.4f,   6,  TimeOfDay.EVENING, Weather.CLOUDY, Behavior.ERRATIC);
        add("Asp",       Rarity.RARE,      Biome.RIVER, 1.0f, 5.0f,  60,  TimeOfDay.DAY,     Weather.SUNNY, Behavior.AGGRESSIVE);
        add("Trout",     Rarity.RARE,      Biome.RIVER, 0.5f, 3.0f,  65,  TimeOfDay.MORNING, Weather.RAIN,  Behavior.AGGRESSIVE);
        add("Salmon",    Rarity.EPIC,      Biome.RIVER, 2.0f, 15.0f, 260, null,              Weather.RAIN,  Behavior.AGGRESSIVE);
        add("River King",Rarity.LEGENDARY, Biome.RIVER, 6.0f, 35.0f, 850, TimeOfDay.MORNING, Weather.FOG,   Behavior.AGGRESSIVE);

        // ------------------- SEA: the southern coast ---------------------
        add("Herring",   Rarity.COMMON,    Biome.SEA,   0.1f, 0.5f,   7,  null,              null,          Behavior.CALM);
        add("Flounder",  Rarity.COMMON,    Biome.SEA,   0.3f, 2.0f,  10,  TimeOfDay.NIGHT,   null,          Behavior.SLUGGISH);
        add("Mackerel",  Rarity.COMMON,    Biome.SEA,   0.2f, 1.0f,   9,  TimeOfDay.DAY,     Weather.SUNNY, Behavior.ERRATIC);
        add("Sea Bass",  Rarity.RARE,      Biome.SEA,   1.0f, 6.0f,  70,  TimeOfDay.EVENING, null,          Behavior.AGGRESSIVE);
        add("Conger Eel",Rarity.RARE,      Biome.SEA,   1.5f, 8.0f,  75,  TimeOfDay.NIGHT,   Weather.FOG,   Behavior.ERRATIC);
        add("Tuna",      Rarity.EPIC,      Biome.SEA,   20f,  120f,  400, TimeOfDay.DAY,     Weather.SUNNY, Behavior.AGGRESSIVE);
        addSecret("Kraken Spawn", Rarity.LEGENDARY, Biome.SEA, 5.0f, 30.0f, 2000, TimeOfDay.NIGHT, Weather.STORM, Behavior.ERRATIC);
    }

    private FishSpeciesRegistry() {
    }

    private static void add(String name, Rarity rarity, Biome biome, float minW, float maxW,
                            int basePrice, TimeOfDay time, Weather weather, Behavior behavior) {
        ALL.add(new FishSpecies(name, rarity, biome, minW, maxW, basePrice, time, weather, behavior, false));
    }

    private static void addSecret(String name, Rarity rarity, Biome biome, float minW, float maxW,
                                  int basePrice, TimeOfDay time, Weather weather, Behavior behavior) {
        ALL.add(new FishSpecies(name, rarity, biome, minW, maxW, basePrice, time, weather, behavior, true));
    }

    public static List<FishSpecies> all() {
        return List.copyOf(ALL);
    }

    /**
     * Weighted random pick of the species that bit, given current conditions.
     * luckMultiplier (rod luck * bait attraction) boosts everything above COMMON.
     */
    public static FishSpecies roll(Biome biome, TimeOfDay time, Weather weather,
                                   double luckMultiplier, Random random) {
        List<FishSpecies> pool = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0;

        for (FishSpecies s : ALL) {
            if (s.biome() != biome) continue;
            double w = s.rarity().spawnWeight;
            if (s.preferredTime() != null && s.preferredTime() == time) w *= TIME_MATCH_BONUS;
            if (s.preferredWeather() != null && s.preferredWeather() == weather) w *= WEATHER_MATCH_BONUS;
            if (s.rarity() != Rarity.COMMON) w *= luckMultiplier;
            pool.add(s);
            weights.add(w);
            total += w;
        }

        double r = random.nextDouble() * total;
        for (int i = 0; i < pool.size(); i++) {
            r -= weights.get(i);
            if (r <= 0) return pool.get(i);
        }
        return pool.get(pool.size() - 1);
    }
}
