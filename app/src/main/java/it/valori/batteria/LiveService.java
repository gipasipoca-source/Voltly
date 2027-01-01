package it.valori.batteria;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import rikka.shizuku.Shizuku;

/**
 * Tiene il widget aggiornato in tempo reale: Android non permette di ricevere le variazioni
 * della batteria da un'app chiusa, quindi serve un servizio in primo piano con una notifica silenziosa.
 * Per lo stesso motivo resta acceso anche per l'avviso di carica (ChargeAlert) quando è attivo, con o senza widget,
 * e mentre c'è un "Bypass una volta" attivo, per rimettere il limite quando finisce anche con l'app chiusa.
 */
public class LiveService extends Service {
    private static final String CHANNEL = "live", PREFS = "settings", KEY = "live";
    private static final int ID = 1;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable recheck = () -> {
        Devices.invalidate();
        refresh(false);
    };
    /** Ogni secondo, a schermo acceso, se il widget mostra corrente o potenza (Android non avvisa quando cambiano). */
    private static final long LIVE_TICK_MS = 1_000;
    private final Runnable liveTick = new Runnable() {
        @Override
        public void run() {
            if (enabled(LiveService.this) && interactive() && BatteryWidget.showsLiveValues(LiveService.this)) {
                BatteryWidget.updateAll(LiveService.this);
            }
            handler.postDelayed(this, LIVE_TICK_MS);
        }
    };
    private final AtomicBoolean endingBypass = new AtomicBoolean();
    private long lastUpdate;
    private int lastLevel = -1, lastStatus = -1, lastPlug = -1, lastTemp = Integer.MIN_VALUE;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String a = intent.getAction();
            if (Intent.ACTION_BATTERY_CHANGED.equals(a)) {
                // Avviso di carica: a ogni variazione, senza i limiti di tempo del widget (le regole non danno mai due avvisi).
                ChargeAlert.onBattery(context, intent);
                // "Bypass una volta": caricatore scollegato o 100% -> torna il limite di prima, anche con l'app chiusa.
                if (Bypass.active(context)) {
                    int sc = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                    int pc = sc > 0 ? intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) * 100 / sc : -1;
                    if (BypassRules.shouldEnd(intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0, pc)) endBypass();
                }
                int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                int plug = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
                int temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
                boolean state = level != lastLevel || status != lastStatus || plug != lastPlug;
                boolean tempChanged = temp != lastTemp;
                lastLevel = level;
                lastStatus = status;
                lastPlug = plug;
                lastTemp = temp;
                long now = SystemClock.elapsedRealtime();
                // Livello e caricatore subito; il resto al massimo ogni 15 secondi, e solo a schermo acceso.
                if (state || (tempChanged || now - lastUpdate > 15_000) && now - lastUpdate > 5_000 && interactive()) {
                    refresh(state);
                }
            } else if (Intent.ACTION_SCREEN_OFF.equals(a)) {
                return;
            } else {
                if (a != null && a.startsWith("android.bluetooth.")) {
                    Devices.onEvent(context, intent);
                    if (android.bluetooth.BluetoothDevice.ACTION_ACL_CONNECTED.equals(a)) {
                        // Dopo la connessione la batteria arriva con qualche secondo di ritardo.
                        handler.removeCallbacks(recheck);
                        handler.postDelayed(recheck, 8_000);
                        handler.postDelayed(recheck, 40_000);
                    }
                }
                // Schermo acceso, sblocco o cambio di tema: si ridisegna subito.
                refresh(false);
            }
        }
    };

    /**
     * Rimette il limite di prima senza la schermata: si collega al servizio Shizuku (stessa identità di MainActivity), scrive il limite
     * e si scollega. Se Shizuku non risponde non cambia niente e si riprova alla prossima variazione della batteria.
     */
    private void endBypass() {
        final int restore = Bypass.restore(this);
        if (restore < 50 || !endingBypass.compareAndSet(false, true)) return;
        final Context app = getApplicationContext();
        new Thread(() -> {
            Shizuku.UserServiceArgs args = null;
            android.content.ServiceConnection conn = null;
            try {
                if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
                final IBatteryService[] svc = new IBatteryService[1];
                final CountDownLatch latch = new CountDownLatch(1);
                args = new Shizuku.UserServiceArgs(new android.content.ComponentName(app.getPackageName(), BatteryService.class.getName()))
                        .daemon(false).processNameSuffix("shizuku").version(BuildConfig.VERSION_CODE);
                conn = new android.content.ServiceConnection() {
                    @Override
                    public void onServiceConnected(android.content.ComponentName name, IBinder binder) {
                        if (binder != null && binder.pingBinder()) svc[0] = IBatteryService.Stub.asInterface(binder);
                        latch.countDown();
                    }

                    @Override
                    public void onServiceDisconnected(android.content.ComponentName name) {
                    }
                };
                Shizuku.bindUserService(args, conn);
                if (latch.await(10, TimeUnit.SECONDS) && svc[0] != null && svc[0].setChargeLimit(restore).trim().isEmpty()) {
                    Bypass.clear(app);
                }
            } catch (Exception ignored) {
                // si riprova alla prossima variazione
            } finally {
                try {
                    if (args != null && conn != null) Shizuku.unbindUserService(args, conn, false);
                } catch (Exception ignored) {
                    // già scollegato
                }
                endingBypass.set(false);
                handler.post(() -> sync(app));
            }
        }, "bypass-end").start();
    }

    private boolean interactive() {
        return getSystemService(PowerManager.class).isInteractive();
    }

    private void refresh(boolean notify) {
        lastUpdate = SystemClock.elapsedRealtime();
        // Con l'aggiornamento in tempo reale spento il servizio serve solo all'avviso di carica: il widget non va toccato.
        if (enabled(this)) BatteryWidget.updateAll(this);
        if (notify) getSystemService(NotificationManager.class).notify(ID, notification());
    }

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel(CHANNEL, Lang.s(this, R.string.widget_updates),
                NotificationManager.IMPORTANCE_MIN);
        channel.setShowBadge(false);
        nm.createNotificationChannel(channel);

        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_BATTERY_CHANGED);
        f.addAction(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        f.addAction(Intent.ACTION_USER_PRESENT);
        f.addAction(Intent.ACTION_CONFIGURATION_CHANGED);
        // Batteria di orologio, cuffie e altri dispositivi collegati.
        f.addAction(Devices.BATTERY_ACTION);
        f.addAction(android.bluetooth.BluetoothAdapter.ACTION_STATE_CHANGED);
        f.addAction(android.bluetooth.BluetoothDevice.ACTION_ACL_CONNECTED);
        f.addAction(android.bluetooth.BluetoothDevice.ACTION_ACL_DISCONNECTED);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(receiver, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(receiver, f);
        handler.postDelayed(liveTick, LIVE_TICK_MS);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Notification n = notification();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(ID, n);
        }
        refresh(false);
        return START_STICKY;
    }

    private Notification notification() {
        Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        boolean widget = widgetLive(this);
        boolean onlyBypass = !widget && !Alerts.chargeOn(this) && Bypass.active(this);
        String text = Lang.s(this, widget ? R.string.widget_updating_in_real_time : onlyBypass ? R.string.bypass_watching : R.string.charge_alert_watching);
        if (b != null) {
            int scale = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int level = scale > 0 ? b.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100 / scale : 0;
            int status = b.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            text = level + "% · " + (status == BatteryManager.BATTERY_STATUS_CHARGING ? Lang.s(this, R.string.charging_3)
                    : status == BatteryManager.BATTERY_STATUS_FULL ? Lang.s(this, R.string.fully_charged_2)
                    : b.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) > 0 ? Lang.s(this, R.string.plugged_in)
                    : Lang.s(this, R.string.discharging_2));
        }
        PendingIntent open = PendingIntent.getActivity(this, 2, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_battery)
                .setContentTitle(Lang.s(this, widget ? R.string.battery : R.string.charge_alert))
                .setContentText(text)
                .setContentIntent(open)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .build();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(recheck);
        handler.removeCallbacks(liveTick);
        try {
            unregisterReceiver(receiver);
        } catch (RuntimeException ignored) {
            // già tolto
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // ---- Avvio e arresto

    static boolean enabled(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, true);
    }

    static void setEnabled(Context context, boolean on) {
        SharedPreferences.Editor e = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        e.putBoolean(KEY, on).apply();
        sync(context);
    }

    /** Il servizio serve al widget: c'è un widget e l'aggiornamento in tempo reale è attivo. */
    static boolean widgetLive(Context context) {
        return enabled(context) && BatteryWidget.hasWidgets(context);
    }

    /** Accende il servizio se serve al widget (in tempo reale) o all'avviso di carica, altrimenti lo spegne. */
    static void sync(Context context) {
        Context app = context.getApplicationContext();
        Intent i = new Intent(app, LiveService.class);
        if (widgetLive(app) || Alerts.chargeOn(app) || Bypass.active(app)) {
            try {
                app.startForegroundService(i);
            } catch (RuntimeException e) {
                // Android non lo permette quando l'app è in secondo piano: riprova all'apertura.
            }
        } else {
            app.stopService(i);
        }
    }
}
