package it.valori.batteria;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

/**
 * Impostazioni delle notifiche di Voltly (file "settings"): avviso di carica (spento finché non si accende in Dettagli),
 * soglia 50–100% a passi di 5 (predefinita 80), suono e vibrazione, notifica degli aggiornamenti (accesa).
 * Tutto gratuito: non c'è nessuna versione "Pro".
 */
final class Alerts {
    private static final String PREFS = "settings";

    private Alerts() {
    }

    private static SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean chargeOn(Context c) {
        return p(c).getBoolean("chargeAlert", false);
    }

    static void setChargeOn(Context c, boolean on) {
        p(c).edit().putBoolean("chargeAlert", on).apply();
    }

    static int threshold(Context c) {
        return ChargeRules.threshold(p(c).getInt("chargeTh", ChargeRules.DEFAULT));
    }

    static void setThreshold(Context c, int percent) {
        p(c).edit().putInt("chargeTh", ChargeRules.threshold(percent)).apply();
    }

    static boolean sound(Context c) {
        return p(c).getBoolean("chargeSound", true);
    }

    static void setSound(Context c, boolean on) {
        p(c).edit().putBoolean("chargeSound", on).apply();
    }

    static boolean vibrate(Context c) {
        return p(c).getBoolean("chargeVibrate", true);
    }

    static void setVibrate(Context c, boolean on) {
        p(c).edit().putBoolean("chargeVibrate", on).apply();
    }

    /** Notifica di Android quando c'è un aggiornamento (insieme al controllo automatico, vedi UpdateNotifier). */
    static boolean updateOn(Context c) {
        return p(c).getBoolean("notifyUpdates", true);
    }

    static void setUpdateOn(Context c, boolean on) {
        p(c).edit().putBoolean("notifyUpdates", on).apply();
    }

    /** Le notifiche di Voltly possono comparire? Falso senza il permesso (Android 13+) o se bloccate nelle impostazioni di Android. */
    static boolean allowed(Context c) {
        try {
            return c.getApplicationContext().getSystemService(NotificationManager.class).areNotificationsEnabled();
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Stato per la pagina (solo numeri e booleani, quindi sicuro da inserire in uno script). */
    static String json(Context c) {
        return "{\"charge\":" + chargeOn(c) + ",\"th\":" + threshold(c) + ",\"sound\":" + sound(c) + ",\"vib\":" + vibrate(c)
                + ",\"upd\":" + updateOn(c) + ",\"auto\":" + Updates.auto(c) + ",\"allowed\":" + allowed(c)
                + ",\"tile\":" + (Build.VERSION.SDK_INT >= 33) + "}";
    }
}
