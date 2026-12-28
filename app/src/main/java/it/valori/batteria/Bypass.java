package it.valori.batteria;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stato del "Bypass una volta" (vedi BypassRules): il limite da ripristinare, conservato nelle impostazioni condivise così lo leggono
 * sia la schermata sia il servizio in primo piano (LiveService), che lo chiude anche ad app chiusa.
 */
final class Bypass {
    private static final String PREFS = "settings", KEY = "bypassRestore";

    private Bypass() {
    }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Il limite da ripristinare (50-99), oppure 0 se non c'è nessun bypass attivo. */
    static int restore(Context c) {
        int v = prefs(c).getInt(KEY, 0);
        return v >= 50 && v < 100 ? v : 0;
    }

    static boolean active(Context c) {
        return restore(c) > 0;
    }

    static void start(Context c, int restoreLimit) {
        prefs(c).edit().putInt(KEY, restoreLimit).apply();
    }

    static void clear(Context c) {
        prefs(c).edit().remove(KEY).apply();
    }
}
