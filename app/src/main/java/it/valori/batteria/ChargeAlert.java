package it.valori.batteria;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.os.BatteryManager;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

/**
 * Avviso di carica: una notifica quando, durante una ricarica, la batteria raggiunge la soglia scelta (regole in ChargeRules).
 * Funziona ad app chiusa: il livello arriva dal servizio in primo piano (LiveService, che resta acceso finché l'avviso è attivo) e,
 * come rete di sicurezza, da un controllo periodico di WorkManager ogni 15 minuti (ChargeWorker). Il calcolo è lo stesso ovunque
 * e tiene il suo stato in "charge": non può mai dare due avvisi per la stessa ricarica.
 */
final class ChargeAlert {
    private static final String PREFS = "charge", WORK = "charge-watch";
    private static final String[] CHANNELS = {"charge_s1v1", "charge_s1v0", "charge_s0v1", "charge_s0v0"};
    static final int ID = 2;
    private static final Object LOCK = new Object();

    private ChargeAlert() {
    }

    /** Memoria di ChargeRules: le preferenze del file "charge". */
    private static final class Prefs implements UpdateFlow.KV {
        private final SharedPreferences p;

        Prefs(Context c) {
            p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        }

        @Override public long getLong(String k, long d) { return p.getLong(k, d); }
        @Override public String getString(String k, String d) { return p.getString(k, d); }
        @Override public boolean getBoolean(String k, boolean d) { return p.getBoolean(k, d); }
        @Override public void putLong(String k, long v) { p.edit().putLong(k, v).apply(); }
        @Override public void putString(String k, String v) { p.edit().putString(k, v).apply(); }
        @Override public void putBoolean(String k, boolean v) { p.edit().putBoolean(k, v).apply(); }
    }

    /** Un cambio della batteria (dal servizio o dall'intento "sticky"): se serve manda la notifica. */
    static void onBattery(Context context, Intent b) {
        if (b == null) return;
        Context app = context.getApplicationContext();
        int level = ChargeRules.percent(b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1), b.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
        boolean plugged = b.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
        int result;
        synchronized (LOCK) {
            result = ChargeRules.step(new Prefs(app), Alerts.chargeOn(app), level, plugged, Alerts.threshold(app));
        }
        if (result == ChargeRules.ALERT) post(app, level, false);
        else if (result == ChargeRules.ENDED) app.getSystemService(NotificationManager.class).cancel(ID);
    }

    /** Legge la batteria adesso e applica le regole (apertura dell'app, controllo periodico, cambio di impostazione). */
    static void check(Context context) {
        Context app = context.getApplicationContext();
        onBattery(app, app.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED)));
    }

    /** Canale per la scelta attuale di suono e vibrazione: uno per combinazione, gli altri si tolgono (i canali non cambiano dopo la creazione). */
    private static String channel(Context c) {
        boolean sound = Alerts.sound(c), vib = Alerts.vibrate(c);
        String id = "charge_s" + (sound ? 1 : 0) + "v" + (vib ? 1 : 0);
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        for (String other : CHANNELS) {
            if (!other.equals(id) && nm.getNotificationChannel(other) != null) nm.deleteNotificationChannel(other);
        }
        if (nm.getNotificationChannel(id) == null) {
            // Senza suono né vibrazione il canale è silenzioso; con uno dei due serve l'importanza predefinita (sotto, Android non li usa).
            NotificationChannel ch = new NotificationChannel(id, Lang.s(c, R.string.channel_charge),
                    sound || vib ? NotificationManager.IMPORTANCE_DEFAULT : NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            if (sound) {
                ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            } else {
                ch.setSound(null, null);
            }
            ch.enableVibration(vib);
            if (vib) ch.setVibrationPattern(new long[]{0, 250, 150, 250});
            nm.createNotificationChannel(ch);
        }
        return id;
    }

    /** Manda la notifica. Falso se Android non permette le notifiche (permesso mancante o bloccate). */
    static boolean post(Context context, int level, boolean test) {
        Context c = context.getApplicationContext();
        if (!Alerts.allowed(c)) return false;
        Context l = Lang.ctx(c);
        int th = Alerts.threshold(c);
        Intent open = new Intent(c, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        Notification n = new Notification.Builder(c, channel(c))
                .setSmallIcon(R.drawable.ic_stat_battery)
                .setContentTitle(test ? l.getString(R.string.charge_alert_test_title) : l.getString(R.string.charge_alert_title, level))
                .setContentText(test ? l.getString(R.string.charge_alert_test_text, th) : l.getString(R.string.charge_alert_text, th))
                .setContentIntent(PendingIntent.getActivity(c, 3, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT))
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_STATUS)
                .build();
        c.getSystemService(NotificationManager.class).notify(ID, n);
        return true;
    }

    /** "Prova la notifica" in Dettagli: stesso canale e stesso aspetto dell'avviso vero, con la percentuale di adesso. */
    static boolean test(Context context) {
        Context app = context.getApplicationContext();
        Intent b = app.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = b == null ? -1 : ChargeRules.percent(b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1), b.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
        return post(app, Math.max(level, 0), true);
    }

    /** Controllo periodico (ogni 15 minuti, il minimo di WorkManager) mentre l'avviso è attivo; spento altrimenti. */
    static void schedule(Context context) {
        Context app = context.getApplicationContext();
        try {
            WorkManager wm = WorkManager.getInstance(app);
            if (Alerts.chargeOn(app)) {
                wm.enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.KEEP,
                        new PeriodicWorkRequest.Builder(ChargeWorker.class, 15, TimeUnit.MINUTES).build());
            } else {
                wm.cancelUniqueWork(WORK);
                app.getSystemService(NotificationManager.class).cancel(ID);
            }
        } catch (RuntimeException e) {
            // WorkManager non disponibile: resta il servizio in primo piano
        }
    }
}
