package it.valori.batteria;

import android.content.Context;

import androidx.work.Worker;
import androidx.work.WorkerParameters;

/**
 * Controllo aggiornamenti in secondo piano, circa ogni ora (WorkManager, solo con la rete). È lo stesso controllo dell'app
 * (UpdateChecker + UpdateFlow, stessi limiti di tempo): se trova una versione nuova, UpdateNotifier manda la notifica di Android.
 */
public class UpdateWorker extends Worker {
    public UpdateWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @Override
    public Result doWork() {
        Context c = getApplicationContext();
        if (!Alerts.updateOn(c) || !Updates.auto(c)) return Result.success();
        if (Updates.beginBackground(c)) {
            ReleaseInfo release = null;
            try {
                release = UpdateChecker.fetch();
            } catch (Exception e) {
                // GitHub non risponde, risposta non valida o limite di richieste: controllo fallito, si riprova più tardi
            }
            Updates.finish(c, release, false);
        }
        UpdateNotifier.maybeNotify(c);
        return Result.success();
    }
}
