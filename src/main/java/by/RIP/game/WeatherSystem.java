package by.RIP.game;

import java.util.Random;

/**
 * Weather changes every 2-5 in-game hours using a simple weighted table.
 * STORM is rare on purpose: storm-only fish should feel like an event.
 */
public class WeatherSystem {

    private final Random random = new Random();

    private Weather current = Weather.SUNNY;
    private int minutesUntilChange = 180;

    /** Called once per in-game minute (driven by GameClock.minuteTicked()). */
    public void minuteTick() {
        minutesUntilChange--;
        if (minutesUntilChange <= 0) {
            current = roll();
            minutesUntilChange = 120 + random.nextInt(181); // 2..5 hours
        }
    }

    private Weather roll() {
        int r = random.nextInt(100);
        if (r < 35) return Weather.SUNNY;
        if (r < 60) return Weather.CLOUDY;
        if (r < 80) return Weather.RAIN;
        if (r < 92) return Weather.FOG;
        return Weather.STORM;
    }

    public Weather getCurrent() {
        return current;
    }
}
