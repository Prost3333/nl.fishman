package by.RIP.quest;

import by.RIP.fishing.Bait;
import by.RIP.fishing.CaughtFish;
import by.RIP.fishing.Rarity;
import by.RIP.tryer.GamePanel;

import java.util.List;

/**
 * Holds the old man's quest chain. Quests are sequential: the next one
 * unlocks when the previous is turned in. NPC dialogue is generated from
 * the active quest state (see dialogueFor()).
 */
public class QuestManager {

    private final GamePanel gp;
    private final List<Quest> chain;

    /** Index of the active quest; == chain.size() when everything is done. */
    private int current = 0;
    /** Whether the active quest has been accepted by talking to the NPC. */
    private boolean accepted = false;

    public QuestManager(GamePanel gp) {
        this.gp = gp;
        chain = List.of(
                new Quest(
                        "A Hungry Old Man",
                        "Hello, stranger! These old bones are hungry.\nCatch 3 fish for me, would you?",
                        "Any luck? I still need %d more fish...",
                        "Wonderful! Here are 200 coins\nand a pack of worms for the trouble.",
                        3, 200,
                        fish -> true),
                new Quest(
                        "Something Shinier",
                        "You know, Princess Alina loves rare fish.\nBring me one RARE fish or better!",
                        "The princess is waiting... catch something RARE!",
                        "Magnificent! She will be delighted.\nTake these 500 coins, friend.",
                        1, 500,
                        fish -> fish.species().rarity() != Rarity.COMMON)
        );
    }

    public void onCatch(CaughtFish fish) {
        if (accepted && current < chain.size()) {
            chain.get(current).onCatch(fish);
        }
    }

    /**
     * Called when the player talks to the old man.
     * Advances quest state and returns the line to show.
     */
    public String dialogueFor() {
        if (current >= chain.size()) {
            return "The lake is generous to those who wait.\nGo on, the fish are calling!";
        }
        Quest q = chain.get(current);
        if (!accepted) {
            accepted = true;
            gp.ui.showMessage("New quest: " + q.title);
            return q.acceptText;
        }
        if (q.isComplete()) {
            gp.stats.earn(q.rewardMoney);
            gp.achievements.onMoneyEarned();
            if (current == 0) {
                gp.inventory.addBait(Bait.WORM, Bait.WORM.packSize); // first quest also teaches bait
            }
            gp.ui.showMessage("Quest complete: " + q.title + " (+" + q.rewardMoney + " coins)");
            current++;
            accepted = false;
            return q.completeText;
        }
        return String.format(q.progressText, q.targetCount - q.getProgress());
    }

    /** Short status line for the inventory screen. */
    public String statusLine() {
        if (current >= chain.size()) return "All quests complete!";
        Quest q = chain.get(current);
        if (!accepted) return "Talk to the old man by the lake...";
        return q.title + ": " + Math.min(q.getProgress(), q.targetCount) + "/" + q.targetCount;
    }
}
