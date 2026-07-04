package by.RIP.achievement;

import by.RIP.fishing.CaughtFish;
import by.RIP.fishing.Rarity;
import by.RIP.game.TimeOfDay;
import by.RIP.game.Weather;
import by.RIP.tryer.GamePanel;

import java.util.EnumSet;
import java.util.Set;

/**
 * Lightweight achievement tracker. Unlocks pop a HUD message —
 * cheap dopamine that costs nothing to maintain.
 */
public class AchievementManager {

    public enum Achievement {
        FIRST_CATCH    ("First Catch",      "Catch your first fish"),
        TEN_FISH       ("Getting Hooked",   "Catch 10 fish"),
        FIFTY_FISH     ("Old Salt",         "Catch 50 fish"),
        FIRST_RARE     ("Something Shiny",  "Catch a rare fish"),
        FIRST_EPIC     ("Deep Dweller",     "Catch an epic fish"),
        FIRST_LEGENDARY("Stuff of Legends", "Catch a legendary fish"),
        NIGHT_OWL      ("Night Owl",        "Catch a fish at night"),
        STORM_CHASER   ("Storm Chaser",     "Catch a fish during a storm"),
        RICH           ("Full Pockets",     "Earn 1000 coins in total");

        public final String title;
        public final String description;

        Achievement(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    private final GamePanel gp;
    private final Set<Achievement> unlocked = EnumSet.noneOf(Achievement.class);

    public AchievementManager(GamePanel gp) {
        this.gp = gp;
    }

    public void onCatch(CaughtFish fish, TimeOfDay time, Weather weather) {
        unlock(Achievement.FIRST_CATCH);
        if (gp.stats.getTotalCaught() >= 10) unlock(Achievement.TEN_FISH);
        if (gp.stats.getTotalCaught() >= 50) unlock(Achievement.FIFTY_FISH);
        Rarity r = fish.species().rarity();
        if (r == Rarity.RARE) unlock(Achievement.FIRST_RARE);
        if (r == Rarity.EPIC) unlock(Achievement.FIRST_EPIC);
        if (r == Rarity.LEGENDARY) unlock(Achievement.FIRST_LEGENDARY);
        if (time == TimeOfDay.NIGHT) unlock(Achievement.NIGHT_OWL);
        if (weather == Weather.STORM) unlock(Achievement.STORM_CHASER);
    }

    public void onMoneyEarned() {
        if (gp.stats.getTotalEarned() >= 1000) unlock(Achievement.RICH);
    }

    private void unlock(Achievement a) {
        if (unlocked.add(a)) {
            gp.ui.showMessage("Achievement: " + a.title + "!");
        }
    }

    public boolean isUnlocked(Achievement a) {
        return unlocked.contains(a);
    }

    public int unlockedCount() {
        return unlocked.size();
    }
}
