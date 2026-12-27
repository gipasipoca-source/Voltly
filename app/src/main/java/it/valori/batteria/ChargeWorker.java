package it.valori.batteria;

import android.content.Context;

import androidx.work.Worker;
import androidx.work.WorkerParameters;

/** Rete di sicurezza dell'avviso di carica: se il servizio in primo piano è stato fermato da Android, ogni 15 minuti rilegge la batteria. */
public class ChargeWorker extends Worker {
    public ChargeWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @Override
    public Result doWork() {
        Context c = getApplicationContext();
        if (Alerts.chargeOn(c)) ChargeAlert.check(c);
        return Result.success();
    }
}
