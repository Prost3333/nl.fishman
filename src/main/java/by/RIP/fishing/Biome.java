package by.RIP.fishing;

/**
 * Water biomes. The current map is one big LAKE; RIVER and SEA species
 * already exist in the registry so new maps only need to pass a different
 * biome to FishSpeciesRegistry.roll().
 */
public enum Biome {
    LAKE("Lake"),
    RIVER("River"),
    SEA("Sea");

    public final String label;

    Biome(String label) {
        this.label = label;
    }
}
