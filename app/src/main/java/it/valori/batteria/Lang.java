package it.valori.batteria;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

/**
 * Lingua dell'app. Scelta: "auto" (predefinita: italiano se il telefono è in italiano, altrimenti inglese),
 * una delle lingue SUPPORTED. I testi sono in res/values (italiano), res/values-en, values-de, values-es e values-fr.
 */
final class Lang {
    private static final String PREFS = "settings", KEY = "lang";
    /** Le lingue dell'app. Se il telefono è in un'altra lingua si usa l'inglese. */
    static final String[] SUPPORTED = {"it", "en", "de", "es", "fr"};

    private Lang() {
    }

    static boolean supported(String code) {
        for (String s : SUPPORTED) if (s.equals(code)) return true;
        return false;
    }

    /** La scelta salvata: "auto" o una lingua supportata. */
    static String pref(Context context) {
        String l = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "auto");
        return supported(l) ? l : "auto";
    }

    static void set(Context context, String choice) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, choice).apply();
    }

    /** La lingua in uso: una tra SUPPORTED. */
    static String get(Context context) {
        String p = pref(context);
        if (!"auto".equals(p)) return p;
        Locale system = Resources.getSystem().getConfiguration().getLocales().get(0);
        return supported(system.getLanguage()) ? system.getLanguage() : "en";
    }

    static boolean it(Context context) {
        return "it".equals(get(context));
    }

    /** Un contesto con la lingua in uso: serve perché la scelta può essere diversa da quella del telefono. */
    static Context ctx(Context context) {
        Configuration cfg = new Configuration(context.getResources().getConfiguration());
        cfg.setLocale(new Locale(get(context)));
        return context.createConfigurationContext(cfg);
    }

    /** Un testo dalle risorse, nella lingua in uso. */
    static String s(Context context, int id) {
        return ctx(context).getString(id);
    }

    /** Formato dei numeri e delle date: it-IT, en-US, de-DE, es-ES o fr-FR. */
    static Locale locale(Context context) {
        switch (get(context)) {
            case "it": return Locale.ITALY;
            case "de": return Locale.GERMANY;
            case "es": return new Locale("es", "ES");
            case "fr": return Locale.FRANCE;
            default: return Locale.US;
        }
    }
}
