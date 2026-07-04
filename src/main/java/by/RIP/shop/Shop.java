package by.RIP.shop;

import by.RIP.fishing.Bait;
import by.RIP.fishing.FishingRod;
import by.RIP.skill.Buff;
import by.RIP.tryer.GamePanel;

import java.util.ArrayList;
import java.util.List;

/**
 * The merchant's shop: one scrolling list. First row sells the whole
 * catch (the money faucet), the rest buy rods, bait packs and buff
 * consumables (the sinks). The Haggler skill raises sell prices.
 * UI rendering lives in UI.drawShopScreen(); this class is pure logic.
 */
public class Shop {

    public static final int LUCKY_CHARM_COST = 150;
    public static final int STRONG_COFFEE_COST = 100;

    /** One selectable row in the shop list. */
    public record Row(String label, String priceLabel, boolean enabled) {
    }

    private final GamePanel gp;
    public int selection = 0;

    public Shop(GamePanel gp) {
        this.gp = gp;
    }

    /** Catch value after the Haggler skill bonus. */
    private int sellValue() {
        return (int) Math.round(gp.inventory.totalFishValue() * gp.skills.sellMult());
    }

    public List<Row> buildRows() {
        List<Row> rows = new ArrayList<>();

        int fishValue = sellValue();
        rows.add(new Row(
                "Sell all fish (" + gp.inventory.getFish().size() + ")",
                fishValue + " c",
                fishValue > 0));

        for (FishingRod rod : FishingRod.values()) {
            if (rod == FishingRod.OLD_ROD) continue;
            boolean owned = gp.inventory.ownsRod(rod);
            boolean unlocked = gp.stats.getLevel() >= rod.requiredLevel;
            String label = rod.label + (owned ? "  [owned]" : unlocked ? "" : "  [lvl " + rod.requiredLevel + "]");
            rows.add(new Row(label, rod.cost + " c",
                    !owned && unlocked && gp.stats.getMoney() >= rod.cost));
        }

        for (Bait bait : Bait.values()) {
            if (bait == Bait.NONE) continue;
            rows.add(new Row(
                    bait.label + " x" + bait.packSize + "  (have " + gp.inventory.baitCount(bait) + ")",
                    bait.packCost + " c",
                    gp.stats.getMoney() >= bait.packCost));
        }

        rows.add(new Row(
                "Lucky Charm — " + Buff.GOLDEN_HOUR.description + ", " + Buff.GOLDEN_HOUR.defaultMinutes + " min",
                LUCKY_CHARM_COST + " c",
                gp.stats.getMoney() >= LUCKY_CHARM_COST));
        rows.add(new Row(
                "Strong Coffee — " + Buff.SECOND_WIND.description + ", " + Buff.SECOND_WIND.defaultMinutes + " min",
                STRONG_COFFEE_COST + " c",
                gp.stats.getMoney() >= STRONG_COFFEE_COST));

        return rows;
    }

    public void moveSelection(int delta) {
        int size = buildRows().size();
        selection = ((selection + delta) % size + size) % size;
    }

    /** Enter pressed on the selected row. */
    public void confirm() {
        int index = selection;

        if (index == 0) {
            int count = gp.inventory.getFish().size();
            int payout = sellValue();
            gp.inventory.sellAllFish();
            if (payout > 0) {
                gp.stats.earn(payout);
                gp.achievements.onMoneyEarned();
                gp.playSE(7); // chest.mp3 — coin-ish placeholder
                gp.ui.showMessage("Sold " + count + " fish for " + payout + " coins!");
            }
            return;
        }
        index--;

        FishingRod[] rods = FishingRod.values();
        int rodRows = rods.length - 1; // OLD_ROD is skipped
        if (index < rodRows) {
            FishingRod rod = rods[index + 1];
            if (gp.inventory.ownsRod(rod)) return;
            if (gp.stats.getLevel() < rod.requiredLevel) {
                gp.ui.showMessage("Reach level " + rod.requiredLevel + " first.");
                return;
            }
            if (gp.stats.spend(rod.cost)) {
                gp.inventory.addRod(rod);
                gp.playSE(7);
                gp.ui.showMessage(rod.label + " equipped!");
            } else {
                gp.ui.showMessage("Not enough coins.");
            }
            return;
        }
        index -= rodRows;

        Bait[] baits = Bait.values();
        if (index < baits.length - 1) {
            Bait bait = baits[index + 1]; // NONE is skipped
            if (gp.stats.spend(bait.packCost)) {
                gp.inventory.addBait(bait, bait.packSize);
                gp.playSE(7);
                gp.ui.showMessage("Bought " + bait.packSize + "x " + bait.label + ". Press B to equip bait.");
            } else {
                gp.ui.showMessage("Not enough coins.");
            }
            return;
        }
        index -= baits.length - 1;

        if (index == 0) buyBuff(Buff.GOLDEN_HOUR, LUCKY_CHARM_COST, "Lucky Charm");
        if (index == 1) buyBuff(Buff.SECOND_WIND, STRONG_COFFEE_COST, "Strong Coffee");
    }

    private void buyBuff(Buff buff, int cost, String itemName) {
        if (gp.stats.spend(cost)) {
            gp.buffs.activate(buff);
            gp.playSE(7);
            gp.ui.showMessage(itemName + ": " + buff.label + " for " + buff.defaultMinutes + " min!");
        } else {
            gp.ui.showMessage("Not enough coins.");
        }
    }
}
