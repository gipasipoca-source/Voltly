package it.valori.batteria;

/**
 * "Bypass una volta": carica al 100% solo per questa ricarica, senza cambiare il limite scelto. Regole in Java puro (si provano fuori dal telefono).
 *
 * Il bypass può partire solo col caricatore collegato, con la batteria sotto il 100% e con un limite attivo da ripristinare.
 * Finisce da solo, e il limite precedente torna, quando il caricatore viene scollegato o la batteria arriva al 100%; oppure subito, se l'utente lo annulla.
 */
final class BypassRules {
    private BypassRules() {
    }

    /** Si può avviare: caricatore collegato, batteria sotto il 100% e un limite (da 50 a 99) da ripristinare. */
    static boolean canStart(boolean plugged, int levelPct, int restoreLimit) {
        return plugged && levelPct >= 0 && levelPct < 100 && restoreLimit >= 50 && restoreLimit < 100;
    }

    /** Il bypass attivo deve finire: caricatore scollegato o batteria al 100%. Se il livello non è leggibile (-1) conta solo il caricatore. */
    static boolean shouldEnd(boolean plugged, int levelPct) {
        return !plugged || levelPct >= 100;
    }
}
