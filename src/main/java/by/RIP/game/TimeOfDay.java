package by.RIP.game;

/** Day phases used by the fish spawn tables and the screen tint. */
public enum TimeOfDay {
    MORNING("Morning"),
    DAY("Day"),
    EVENING("Evening"),
    NIGHT("Night");

    public final String label;

    TimeOfDay(String label) {
        this.label = label;
    }
}
