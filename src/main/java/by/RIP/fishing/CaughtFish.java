package by.RIP.fishing;

/**
 * A concrete fish in the player's inventory: species + rolled weight.
 * Price scales with how close the weight is to the species maximum,
 * so a trophy-size common can outsell a tiny rare.
 */
public record CaughtFish(FishSpecies species, float weight) {

    public int price() {
        double sizeFactor = 0.5 + (weight / species().maxWeight());
        return Math.max(1, (int) Math.round(species().basePrice() * sizeFactor));
    }

    public int xp() {
        return species().rarity().baseXp + (int) (weight * 2);
    }

    public String displayName() {
        return species().name();
    }
}
