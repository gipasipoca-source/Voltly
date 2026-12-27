package it.valori.batteria;

/**
 * Regole dell'avviso di carica, in Java puro (nessuna classe di Android: si provano anche fuori dal telefono).
 *
 * Una "ricarica" è il periodo in cui il caricatore resta collegato (plugged diverso da 0, non lo stato "in carica": con il limite
 * di carica di Samsung il telefono resta collegato ma non carica). L'avviso arriva una sola volta per ricarica, quando il livello
 * sale fino alla soglia scelta o la supera:
 *   - se si collega il caricatore con la batteria già alla soglia (o sopra) non c'è niente da segnalare: la ricarica parte "già avvisata";
 *   - cambiando la soglia durante la ricarica non si avvisa una seconda volta; se il livello è già sopra la nuova soglia non si avvisa;
 *   - scollegato il caricatore la ricarica finisce e la successiva ricomincia da capo.
 * Lo stato sta in una piccola memoria (KV): così lo stesso calcolo può essere chiamato da più punti (servizio, controllo periodico,
 * apertura dell'app) senza mai dare due avvisi.
 */
final class ChargeRules {
    static final int MIN = 50, MAX = 100, STEP = 5, DEFAULT = 80;
    /** Esiti di step(). */
    static final int NONE = 0, ALERT = 1, ENDED = 2;

    private ChargeRules() {
    }

    /** Soglia valida: da 50 a 100 a passi di 5 (un altro valore si porta al passo più vicino). */
    static int threshold(int v) {
        if (v <= MIN) return MIN;
        if (v >= MAX) return MAX;
        return MIN + Math.round((v - MIN) / (float) STEP) * STEP;
    }

    /** Livello in percentuale da livello e scala di Android; -1 se non è leggibile. */
    static int percent(int level, int scale) {
        if (level < 0 || scale <= 0) return -1;
        return Math.min(100, level * 100 / scale);
    }

    /**
     * Un passo: livello (0–100, -1 se non letto), caricatore collegato, soglia scelta.
     * Restituisce ALERT quando va mandata la notifica, ENDED quando la ricarica è appena finita (si può togliere la notifica), altrimenti NONE.
     */
    static int step(UpdateFlow.KV kv, boolean enabled, int level, boolean plugged, int threshold) {
        if (level < 0) return NONE;
        if (!enabled || !plugged) {
            if (!kv.getBoolean("session", false)) return NONE;
            kv.putBoolean("session", false);
            kv.putBoolean("alerted", false);
            return ENDED;
        }
        int th = threshold(threshold);
        if (!kv.getBoolean("session", false)) {
            kv.putBoolean("session", true);
            kv.putLong("th", th);
            kv.putBoolean("alerted", level >= th);
            return NONE;
        }
        if (kv.getLong("th", -1) != th) {
            // Soglia cambiata durante la ricarica: se il livello è già sopra la nuova soglia non si avvisa (l'utente lo sa: l'ha appena scelta).
            kv.putLong("th", th);
            if (!kv.getBoolean("alerted", false) && level >= th) kv.putBoolean("alerted", true);
            return NONE;
        }
        if (!kv.getBoolean("alerted", false) && level >= th) {
            kv.putBoolean("alerted", true);
            return ALERT;
        }
        return NONE;
    }
}
