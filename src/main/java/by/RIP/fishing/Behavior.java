package by.RIP.fishing;

/**
 * How a hooked fish fights. Drives the reeling minigame:
 * markerSpeed = how fast the indicator sweeps, zoneWidth = size of the
 * green "hit" zone (0..1 of the bar). Erratic fish also jitter the marker.
 */
public enum Behavior {
    //          label         marker  zone   jitter
    SLUGGISH  ("Sluggish",    0.008,  0.32,  false),
    CALM      ("Calm",        0.012,  0.28,  false),
    AGGRESSIVE("Aggressive",  0.020,  0.20,  false),
    ERRATIC   ("Erratic",     0.015,  0.22,  true);

    public final String label;
    public final double markerSpeed;
    public final double zoneWidth;
    public final boolean jitter;

    Behavior(String label, double markerSpeed, double zoneWidth, boolean jitter) {
        this.label = label;
        this.markerSpeed = markerSpeed;
        this.zoneWidth = zoneWidth;
        this.jitter = jitter;
    }
}
