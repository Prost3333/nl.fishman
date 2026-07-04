package by.RIP.fishing;

import by.RIP.tryer.GamePanel;

import java.util.Random;

/**
 * The fishing minigame, replacing the old pure-random CPU roll.
 *
 * Flow (all frame-based, 60 FPS):
 *   IDLE -> tryStart(): player near water, has energy, inventory not full.
 *   WAITING: random delay (shortened by bait). F again cancels the cast.
 *   BITE:    "!" appears for rod.biteWindowFrames. Press F in time to hook.
 *   REELING: a marker sweeps a bar; press F while it is inside the green
 *            zone. Each hit moves the zone and adds progress; a miss costs
 *            escape time. Land rarity.hitsToLand hits before the escape
 *            timer empties.
 *   CAUGHT / ESCAPED: result window, any key returns to play.
 *
 * Difficulty comes from data, not code: Behavior sets marker speed and
 * zone size, Rarity sets hits needed and escape time, the rod eases both.
 */
public class FishingMinigame {

    public enum Phase { IDLE, WAITING, BITE, REELING, CAUGHT, ESCAPED }

    private static final int MISS_PENALTY_FRAMES = 90;

    private final GamePanel gp;
    private final Random random = new Random();

    private Phase phase = Phase.IDLE;
    private int timer = 0;

    private FishSpecies hookedSpecies;
    private CaughtFish result;
    private int resultXp;
    private boolean leveledUp;

    // reeling state, all in 0..1 bar coordinates
    private double markerPos;
    private double markerVel;
    private double zoneCenter;
    private double zoneWidth;
    private int hits;
    private int hitsNeeded;
    private int escapeFrames;
    private int escapeFramesMax;

    public FishingMinigame(GamePanel gp) {
        this.gp = gp;
    }

    // ------------------------------ input ------------------------------

    /** F pressed in play state: try to cast. */
    public void tryStart() {
        if (phase != Phase.IDLE) return;
        if (!isNearWater()) {
            gp.ui.showMessage("There is no water nearby.");
            return;
        }
        int castCost = gp.buffs.freeCasts() ? 0 : gp.skills.castCost();
        if (!gp.stats.canCast(castCost)) {
            gp.ui.showMessage("Too tired to fish... wait a while.");
            return;
        }
        if (gp.inventory.isFull()) {
            gp.ui.showMessage("Your bag is full of fish! Sell some first.");
            return;
        }

        gp.stats.payCastEnergy(castCost);
        Bait bait = gp.inventory.consumeActiveBait();

        // 2..6 seconds base, shortened by bait and the Fish Frenzy buff
        int delay = (int) ((120 + random.nextInt(240)) * bait.biteSpeed * gp.buffs.biteDelayMult());
        // remember attraction for the spawn roll when the bite happens
        pendingAttraction = bait.attraction;

        timer = delay;
        phase = Phase.WAITING;
        gp.gameState = gp.fishingState;
        gp.player.direction = "fisher";
        gp.playSE(4); // start_fishing.mp3
    }

    private double pendingAttraction = 1.0;

    /** F pressed while fishing. */
    public void pressAction() {
        switch (phase) {
            case WAITING -> finish(); // reel in early, cancel the cast
            case BITE -> hook();
            case REELING -> reelHit();
            case CAUGHT, ESCAPED -> finish();
            case IDLE -> { }
        }
    }

    // ------------------------------ update ------------------------------

    public void update() {
        switch (phase) {
            case WAITING -> {
                timer--;
                if (timer <= 0) {
                    phase = Phase.BITE;
                    timer = gp.inventory.getEquippedRod().biteWindowFrames
                            + gp.skills.biteWindowBonus();
                }
            }
            case BITE -> {
                timer--;
                if (timer <= 0) escape("It nibbled... and left.");
            }
            case REELING -> {
                markerPos += markerVel;
                if (hookedSpecies.behavior().jitter && random.nextInt(20) == 0) {
                    markerVel = -markerVel; // erratic fish reverse direction
                }
                if (markerPos >= 1.0) { markerPos = 1.0; markerVel = -Math.abs(markerVel); }
                if (markerPos <= 0.0) { markerPos = 0.0; markerVel = Math.abs(markerVel); }

                escapeFrames--;
                if (escapeFrames <= 0) escape("The " + displayName(hookedSpecies) + " broke the line!");
            }
            case IDLE, CAUGHT, ESCAPED -> { }
        }
    }

    // ------------------------------ phases ------------------------------

    private void hook() {
        FishingRod rod = gp.inventory.getEquippedRod();
        hookedSpecies = FishSpeciesRegistry.roll(
                currentBiome(),
                gp.gameClock.getTimeOfDay(),
                gp.weatherSystem.getCurrent(),
                rod.luck * pendingAttraction * gp.skills.luckMult() * gp.buffs.luckMult(),
                random);

        Behavior b = hookedSpecies.behavior();
        markerPos = 0;
        markerVel = b.markerSpeed;
        zoneWidth = Math.min(0.45, b.zoneWidth + rod.zoneBonus + gp.skills.zoneBonus());
        moveZone();
        hits = 0;
        hitsNeeded = hookedSpecies.rarity().hitsToLand;
        escapeFramesMax = (int) (hookedSpecies.rarity().escapeFrames * gp.skills.escapeTimeMult());
        escapeFrames = escapeFramesMax;
        phase = Phase.REELING;
    }

    /**
     * Biome by world region: the south coast (and its island) is SEA,
     * the river band on the east is RIVER, all other water is LAKE.
     * Keeps biomes data-free: the map redesign placed water accordingly.
     */
    public Biome currentBiome() {
        int col = gp.player.worldX / gp.tileSize;
        int row = gp.player.worldY / gp.tileSize;
        if (row >= 36) return Biome.SEA;
        if (col >= 34 && col <= 40) return Biome.RIVER;
        return Biome.LAKE;
    }

    private void reelHit() {
        if (Math.abs(markerPos - zoneCenter) <= zoneWidth / 2) {
            hits++;
            moveZone();
            if (hits >= hitsNeeded) {
                land();
            }
        } else {
            escapeFrames -= MISS_PENALTY_FRAMES;
        }
    }

    private void moveZone() {
        zoneCenter = zoneWidth / 2 + random.nextDouble() * (1.0 - zoneWidth);
    }

    private void land() {
        // weight skewed toward small fish; big ones should feel special
        FishSpecies s = hookedSpecies;
        double roll = random.nextDouble();
        float weight = (float) (s.minWeight()
                + roll * roll * (s.maxWeight() - s.minWeight())
                * gp.inventory.getEquippedRod().weightBonus);
        weight = Math.min(weight, s.maxWeight());
        weight = Math.round(weight * 100f) / 100f;

        result = new CaughtFish(s, weight);
        gp.inventory.addFish(result);
        gp.stats.registerCatch(s.rarity());
        resultXp = result.xp();
        leveledUp = gp.stats.addXp(resultXp);

        gp.achievements.onCatch(result, gp.gameClock.getTimeOfDay(), gp.weatherSystem.getCurrent());
        gp.questManager.onCatch(result);

        phase = Phase.CAUGHT;
        gp.playSE(5); // catch.mp3
    }

    private void escape(String message) {
        escapeMessage = message;
        phase = Phase.ESCAPED;
    }

    private String escapeMessage = "";

    private void finish() {
        phase = Phase.IDLE;
        hookedSpecies = null;
        result = null;
        gp.player.direction = "stay";
        gp.gameState = gp.playState;
    }

    // --------------------------- helpers / UI ---------------------------

    /** Secret fish show as "???" until caught for the first time. */
    private String displayName(FishSpecies s) {
        return s.secret() ? "???" : s.name();
    }

    /** Player can fish when any tile in a small radius around them is water. */
    private boolean isNearWater() {
        int centerX = gp.player.worldX + gp.player.solidArea.x + gp.player.solidArea.width / 2;
        int centerY = gp.player.worldY + gp.player.solidArea.y + gp.player.solidArea.height / 2;
        int col = centerX / gp.tileSize;
        int row = centerY / gp.tileSize;

        for (int dc = -1; dc <= 1; dc++) {
            for (int dr = -1; dr <= 1; dr++) {
                int c = col + dc;
                int r = row + dr;
                if (c < 0 || r < 0 || c >= gp.maxWorldCol || r >= gp.maxWorldRow) continue;
                int tileNum = gp.tileManager.mapTileNum[c][r];
                if (gp.tileManager.tile[tileNum] != null && gp.tileManager.tile[tileNum].fishArea) {
                    return true;
                }
            }
        }
        return false;
    }

    public Phase getPhase() { return phase; }
    public double getMarkerPos() { return markerPos; }
    public double getZoneCenter() { return zoneCenter; }
    public double getZoneWidth() { return zoneWidth; }
    public int getHits() { return hits; }
    public int getHitsNeeded() { return hitsNeeded; }
    public double getEscapeRatio() { return escapeFramesMax == 0 ? 0 : (double) escapeFrames / escapeFramesMax; }
    public CaughtFish getResult() { return result; }
    public int getResultXp() { return resultXp; }
    public boolean isLeveledUp() { return leveledUp; }
    public String getEscapeMessage() { return escapeMessage; }

    /** Name shown during reeling — secrets stay hidden until landed. */
    public String getHookedDisplayName() {
        return hookedSpecies == null ? "" : displayName(hookedSpecies);
    }

    public Rarity getHookedRarity() {
        return hookedSpecies == null ? null : hookedSpecies.rarity();
    }
}
