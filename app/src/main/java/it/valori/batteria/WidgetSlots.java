package it.valori.batteria;

/** Le due voci del widget che si possono cambiare (la terza e la quarta; le prime due restano temperatura e limite). Java puro. */
final class WidgetSlots {
    static final String[] ALL = {"cycles", "health", "voltage", "current", "power", "capacity"};
    static final String DEFAULT_3 = "cycles", DEFAULT_4 = "health";

    private WidgetSlots() {}

    static boolean valid(String key) {
        if (key == null) return false;
        for (String k : ALL) if (k.equals(key)) return true;
        return false;
    }

    /** Un valore salvato o ricevuto dalla pagina: se non è una voce nota vale quella predefinita. */
    static String normalize(String key, String fallback) {
        return valid(key) ? key : fallback;
    }
}
