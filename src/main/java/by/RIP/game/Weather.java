package by.RIP.game;

/** Weather states. Each fish species can prefer one of these. */
public enum Weather {
    SUNNY("Sunny"),
    CLOUDY("Cloudy"),
    RAIN("Rain"),
    FOG("Fog"),
    STORM("Storm");

    public final String label;

    Weather(String label) {
        this.label = label;
    }
}
