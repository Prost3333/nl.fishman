package by.RIP.quest;

import by.RIP.fishing.CaughtFish;

import java.util.function.Predicate;

/**
 * One quest in a chain: a catch-condition, a target count and a coin reward.
 * The condition predicate keeps quest logic data-driven — new quests are
 * one constructor call in QuestManager, no new classes.
 */
public class Quest {

    public final String title;
    public final String acceptText;   // old man's line when handing it out
    public final String progressText; // line while in progress
    public final String completeText; // line when turning it in
    public final int targetCount;
    public final int rewardMoney;
    private final Predicate<CaughtFish> condition;

    private int progress = 0;

    public Quest(String title, String acceptText, String progressText, String completeText,
                 int targetCount, int rewardMoney, Predicate<CaughtFish> condition) {
        this.title = title;
        this.acceptText = acceptText;
        this.progressText = progressText;
        this.completeText = completeText;
        this.targetCount = targetCount;
        this.rewardMoney = rewardMoney;
        this.condition = condition;
    }

    public void onCatch(CaughtFish fish) {
        if (!isComplete() && condition.test(fish)) {
            progress++;
        }
    }

    public boolean isComplete() {
        return progress >= targetCount;
    }

    public int getProgress() {
        return progress;
    }
}
