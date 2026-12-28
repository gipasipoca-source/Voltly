package it.valori.batteria;

import android.content.Context;
import android.content.res.Configuration;

/**
 * Tema scelto dall'utente: "auto" (segue Android), "light", "dark", "amoled" (nero puro), "dynamic" (colori di Android 12+, solo nell'app) o "newspaper" (Giornale: carta avorio
 * o nera, solo nell'app; una sola voce, il chiaro o scuro lo decide Android).
 * "dieselpunk": tema fisso scuro in stile art déco (verde petrolio, ottone, rame), solo nell'app; la pagina disegna il manometro al posto della scheda della batteria.
 * Il widget con "dynamic", "newspaper", "dieselpunk" e "futuristic" si comporta come "auto": segue il chiaro o scuro di Android.
 */
final class Theme {
    static final int BG_LIGHT = 0xFFF2F2F4, BG_DARK = 0xFF000000;
    /** Sfondo del Giornale (carta avorio di giorno, carta nera di notte): stesso valore della pagina (--bg). */
    static final int PAPER_LIGHT = 0xFFF4ECD8, PAPER_DARK = 0xFF0D0B08;
    /** Sfondo del Dieselpunk (verde petrolio scuro): stesso valore della pagina (--bg). */
    static final int DIESEL_BG = 0xFF0E1A1A, FUTURE_BG = 0xFF04050E;
    private static final String PREFS = "settings", KEY = "theme";

    private Theme() {
    }

    static String get(Context context) {
        String t = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "auto");
        return "light".equals(t) || "dark".equals(t) || "amoled".equals(t) || "dynamic".equals(t) || "newspaper".equals(t) || "dieselpunk".equals(t) || "futuristic".equals(t) ? t : "auto";
    }

    static boolean valid(String theme) {
        return "auto".equals(theme) || "light".equals(theme) || "dark".equals(theme) || "amoled".equals(theme)
                || "dynamic".equals(theme) || "newspaper".equals(theme) || "dieselpunk".equals(theme) || "futuristic".equals(theme);
    }

    /** Vero se il tema è fisso (chiaro, scuro, Amoled); in automatico, dinamico e Giornale i colori seguono Android. */
    static boolean manual(Context context) {
        String t = get(context);
        return "light".equals(t) || "dark".equals(t) || "amoled".equals(t);
    }

    static boolean dynamic(Context context) {
        return "dynamic".equals(get(context));
    }

    static boolean newspaper(Context context) {
        return "newspaper".equals(get(context));
    }

    /** Vero con il tema Dieselpunk: scuro sempre, nell'app; per il widget non cambia nulla (night() segue Android). */
    static boolean dieselpunk(Context context) {
        return "dieselpunk".equals(get(context));
    }

    /** Vero con il tema Futuristico: scuro sempre, nell'app; per il widget non cambia nulla (night() segue Android). */
    static boolean futuristic(Context context) {
        return "futuristic".equals(get(context));
    }

    /** Vero se Android è in modalità scura. */
    static boolean systemNight(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static void set(Context context, String theme) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, theme).apply();
    }

    static boolean amoled(Context context) {
        return "amoled".equals(get(context));
    }

    /** Vero se ora va usato il tema scuro. */
    static boolean night(Context context) {
        switch (get(context)) {
            case "dark":
            case "amoled":
                return true;
            case "light":
                return false;
            default:
                return systemNight(context);
        }
    }
}
