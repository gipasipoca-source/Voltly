package it.valori.batteria;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

/**
 * Notifica di Android per un aggiornamento disponibile, in più della finestra e del promemoria in alto (che restano com'erano).
 * Il controllo in secondo piano è un lavoro periodico di WorkManager ogni ora (UpdateWorker) con rete disponibile; si programma solo
 * se "Controllo automatico" e "Notifica aggiornamenti" sono accesi. Le regole (mai due volte la stessa versione, "Più tardi" 24 ore)
 * sono in UpdateFlow.notifyDue. Toccare la notifica apre l'app con la finestra dell'aggiornamento.
 */
final class UpdateNotifier {
    static final String CHANNEL = "updates", EXTRA = "open", EXTRA_UPDATE = "update";
    static final int ID = 3;
    private static final String WORK = "update-check";
    private static final Object LOCK = new Object();
    /** L'app è in primo piano: lì c'è già la finestra, non serve la notifica. */
    static volatile boolean visible;

    private UpdateNotifier() {
    }

    /** Programma il controllo ogni ora se serve, altrimenti lo toglie (con la notifica già mostrata). */
    static void sync(Context context) {
        Context app = context.getApplicationContext();
        try {
            WorkManager wm = WorkManager.getInstance(app);
            if (Alerts.updateOn(app) && Updates.auto(app)) {
                wm.enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.KEEP,
                        new PeriodicWorkRequest.Builder(UpdateWorker.class, 1, TimeUnit.HOURS)
                                .setConstraints(new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                                .build());
            } else {
                wm.cancelUniqueWork(WORK);
                cancel(app);
            }
        } catch (RuntimeException e) {
            // WorkManager non disponibile: resta il controllo all'apertura dell'app
        }
    }

    /** Manda la notifica se la versione trovata è nuova per la notifica, non è in "Più tardi" e l'app non è aperta. Vero se l'ha mandata. */
    static boolean maybeNotify(Context context) {
        Context c = context.getApplicationContext();
        if (!Alerts.updateOn(c) || !Updates.auto(c) || visible || !Alerts.allowed(c)) return false;
        synchronized (LOCK) {
            if (!Updates.notificationDue(c)) return false;
            String version = Updates.latest(c);
            post(c, version);
            // Segnata solo dopo averla mandata: senza permesso si riprova all'ora dopo, appena Android la permette.
            Updates.notified(c, version);
            return true;
        }
    }

    private static void post(Context c, String version) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        // Canale a parte, silenzioso: lo si può regolare (o spegnere) dalle impostazioni di Android senza toccare l'avviso di carica.
        NotificationChannel ch = new NotificationChannel(CHANNEL, Lang.s(c, R.string.channel_updates), NotificationManager.IMPORTANCE_LOW);
        ch.setShowBadge(false);
        nm.createNotificationChannel(ch);
        Context l = Lang.ctx(c);
        Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_battery)
                .setContentTitle(l.getString(R.string.update_notif_title))
                .setContentText(l.getString(R.string.update_notif_text, version))
                .setContentIntent(open(c))
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .build();
        nm.notify(ID, n);
    }

    /** Apre l'app dalla notifica: MainActivity vede l'extra e fa comparire la finestra dell'aggiornamento. */
    private static PendingIntent open(Context c) {
        Intent i = new Intent(c, MainActivity.class).putExtra(EXTRA, EXTRA_UPDATE)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(c, 5, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void cancel(Context context) {
        context.getApplicationContext().getSystemService(NotificationManager.class).cancel(ID);
    }
}
