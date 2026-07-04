package by.RIP.game;

/**
 * In-game clock. One real second (60 frames) = one in-game minute,
 * so a full day/night cycle lasts 24 real minutes.
 *
 * Drives: time-of-day fish preferences, the night tint overlay
 * and energy regeneration ticks.
 */
public class GameClock {

    private static final int FRAMES_PER_MINUTE = 60;

    private int frameCounter = 0;
    private int minuteOfDay = 8 * 60; // start at 08:00
    private int day = 1;

    /** True exactly on the frame an in-game minute ticks over (regen hooks). */
    private boolean minuteTicked = false;

    public void update() {
        minuteTicked = false;
        frameCounter++;
        if (frameCounter >= FRAMES_PER_MINUTE) {
            frameCounter = 0;
            minuteOfDay++;
            minuteTicked = true;
            if (minuteOfDay >= 24 * 60) {
                minuteOfDay = 0;
                day++;
            }
        }
    }

    public boolean minuteTicked() {
        return minuteTicked;
    }

    public int getDay() {
        return day;
    }

    public int getHour() {
        return minuteOfDay / 60;
    }

    public int getMinute() {
        return minuteOfDay % 60;
    }

    public String formatted() {
        return String.format("Day %d  %02d:%02d", day, getHour(), getMinute());
    }

    public TimeOfDay getTimeOfDay() {
        int h = getHour();
        if (h >= 5 && h < 10) return TimeOfDay.MORNING;
        if (h >= 10 && h < 17) return TimeOfDay.DAY;
        if (h >= 17 && h < 21) return TimeOfDay.EVENING;
        return TimeOfDay.NIGHT;
    }

    /**
     * Darkness of the night overlay, 0 (noon) .. 170 (deep night).
     * Ramps smoothly through evening and morning so there is no hard cut.
     */
    public int getDarknessAlpha() {
        int m = minuteOfDay;
        int night = 170;
        // 21:00..22:00 fade in, 04:00..06:00 fade out
        if (m >= 22 * 60 || m < 4 * 60) return night;
        if (m >= 21 * 60) return night * (m - 21 * 60) / 60;
        if (m < 6 * 60) return night * (6 * 60 - m) / 120;
        // light evening haze 18:00..21:00
        if (m >= 18 * 60) return 50 * (m - 18 * 60) / 180;
        return 0;
    }
}
