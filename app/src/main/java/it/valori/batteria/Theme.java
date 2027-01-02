package it.valori.batteria;

import android.content.Context;
import android.content.res.Configuration;

/**
 * Tema scelto dall'utente: "auto" (segue Android), "light", "dark", "amoled" (nero puro), "dynamic" (colori di Android 12+, solo nell'app) o "newspaper" (Giornale: carta avorio
 * o nera, solo nell'app; una sola voce, il chiaro o scuro lo decide Android).
 * "dieselpunk": tema fisso scuro in stile art déco (verde petrolio, ottone, rame), solo nell'app; la pagina disegna il manometro al posto della scheda della batteria.
 * "sunset": tema fisso scuro con sfumatura viola-arancio, solo nell'app.
 * "glass": tema fisso chiaro in stile vetro liquido (sfondo di sfumature morbide, schede di vetro traslucido), solo nell'app.
 * "pixel": tema fisso scuro in stile videogioco retrò (blu notte, font a pixel), solo nell'app. Un valore salvato che non esiste più (il vecchio "futuristic") torna ad "auto".
 * Il widget con "dynamic", "newspaper", "dieselpunk", "pixel", "sunset" e "glass" si comporta come "auto": segue il chiaro o scuro di Android.
 */
final class Theme {
    static final int BG_LIGHT = 0xFFF2F2F4, BG_DARK = 0xFF000000;
    /** Sfondo del Giornale (carta avorio di giorno, carta nera di notte): stesso valore della pagina (--bg). */
    static final int PAPER_LIGHT = 0xFFF4ECD8, PAPER_DARK = 0xFF0D0B08;
    /** Sfondo del Dieselpunk (verde petrolio scuro): stesso valore della pagina (--bg). */
    static final int DIESEL_BG = 0xFF0E1A1A;
    /** Sfondo del Pixel (blu notte): stesso valore della pagina (--bg). */
    static final int PIXEL_BG = 0xFF14122B;
    /** Sfondo del Tramonto (viola profondo, cima della sfumatura): stesso valore della pagina (--bg). */
    static final int SUNSET_BG = 0xFF2B1055;
    /** Sfondo del Vetro liquido (azzurro chiaro, cima della sfumatura): stesso valore della pagina (--bg). */
    static final int GLASS_BG = 0xFFDCE6FF;
    private static final String PREFS = "settings", KEY = "theme", KEY_FPS = "pixelFps";
    /** Fotogrammi al secondo del labirinto del tema Pixel: 30 (predefinito) o 60. */
    static final int FPS_DEFAULT = 30, FPS_HIGH = 60;

    private Theme() {
    }

    static String get(Context context) {
        String t = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "auto");
        return "light".equals(t) || "dark".equals(t) || "amoled".equals(t) || "dynamic".equals(t) || "newspaper".equals(t) || "dieselpunk".equals(t) || "pixel".equals(t) || "sunset".equals(t) || "glass".equals(t) ? t : "auto";
    }

    static boolean valid(String theme) {
        return "auto".equals(theme) || "light".equals(theme) || "dark".equals(theme) || "amoled".equals(theme)
                || "dynamic".equals(theme) || "newspaper".equals(theme) || "dieselpunk".equals(theme) || "pixel".equals(theme) || "sunset".equals(theme) || "glass".equals(theme);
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

    /** Vero con il tema Pixel: scuro sempre, nell'app; per il widget non cambia nulla (night() segue Android). */
    static boolean pixel(Context context) {
        return "pixel".equals(get(context));
    }

    /** Vero con il tema Tramonto: scuro sempre, nell'app; per il widget non cambia nulla (night() segue Android). */
    static boolean sunset(Context context) {
        return "sunset".equals(get(context));
    }

    /** Vero con il tema Vetro liquido: chiaro sempre, nell'app; per il widget non cambia nulla (night() segue Android). */
    static boolean glass(Context context) {
        return "glass".equals(get(context));
    }

    /** Vero se Android è in modalità scura. */
    static boolean systemNight(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static void set(Context context, String theme) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, theme).apply();
    }

    /** Fotogrammi al secondo scelti per il labirinto del tema Pixel; un valore salvato che non è 30 o 60 conta come 30. */
    static int pixelFps(Context context) {
        int v = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_FPS, FPS_DEFAULT);
        return validFps(v) ? v : FPS_DEFAULT;
    }

    static boolean validFps(int fps) {
        return fps == FPS_DEFAULT || fps == FPS_HIGH;
    }

    static void setPixelFps(Context context, int fps) {
        if (!validFps(fps)) return;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_FPS, fps).apply();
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
