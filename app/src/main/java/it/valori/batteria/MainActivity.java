package it.valori.batteria;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rikka.shizuku.Shizuku;

/** Legge i valori della batteria ogni secondo e li passa alla schermata HTML. */
public class MainActivity extends Activity implements Runnable {
    private WebView web;

    // Shizuku è facoltativo: serve per i dati che Android non passa alle app.
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private Shizuku.UserServiceArgs serviceArgs;
    private volatile IBatteryService service;
    private final java.util.concurrent.atomic.AtomicBoolean bypassEnding = new java.util.concurrent.atomic.AtomicBoolean();
    private volatile String dump;
    private boolean binding, asked;
    private volatile long lastRead;
    private volatile String limitError = "";
    private volatile int writes;
    private double design;
    // I consumi per app sono lenti da leggere: hanno un thread tutto loro.
    private final ExecutorService slow = Executors.newSingleThreadExecutor();
    // Inclinazione del telefono per il riflesso del vetro (tema Dieselpunk): il sensore resta acceso solo se la pagina lo chiede e l'app è aperta.
    private volatile boolean tiltWanted;
    private boolean tiltOn;
    private long tiltSent;
    private final SensorEventListener tiltListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent e) {
            long now = SystemClock.uptimeMillis();
            if (!Tilt.due(tiltSent, now) || web == null || e.values.length < 2) return;
            tiltSent = now;
            int rot = 0;
            try {
                rot = getWindowManager().getDefaultDisplay().getRotation();
            } catch (Exception ignored) {
            }
            float[] t = Tilt.screen(e.values[0], e.values[1], rot);
            web.evaluateJavascript(String.format(java.util.Locale.US, "window.tilt && tilt(%.3f,%.3f)", t[0], t[1]), null);
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private volatile boolean loadingUsage;
    private final Map<String, String> icons = new HashMap<>();
    private final ExecutorService device = Executors.newSingleThreadExecutor();
    private volatile boolean loadingDevice;
    // Il controllo aggiornamenti ha un thread suo: la rete non deve rallentare le letture della batteria.
    private final ExecutorService updater = Executors.newSingleThreadExecutor();

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (binder != null && binder.pingBinder()) {
                service = IBatteryService.Stub.asInterface(binder);
            }
            binding = false;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            service = null;
            binding = false;
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        handleIntent(getIntent());
        // Aggiornamento scaricato e mai installato di una sessione precedente: si toglie; poi si ascolta lo scaricamento in corso.
        Installer.cleanup(this);
        Installer.setListener(installListener);
        serviceArgs = new Shizuku.UserServiceArgs(
                new ComponentName(getPackageName(), BatteryService.class.getName()))
                .daemon(false)
                .processNameSuffix("shizuku")
                .version(BuildConfig.VERSION_CODE);
        web = new WebView(this);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);   // niente effetto elastico del WebView: con lo swipe tra le schede spostava in alto cornice, scritte e barra
        web.getSettings().setJavaScriptEnabled(true);
        design = designCapacity();
        // La pagina è solo quella inclusa nell'app: l'unica funzione esposta è il limite di carica.
        web.addJavascriptInterface(new Object() {
            /**
             * "Bypass una volta": toglie il limite solo per questa ricarica. Il limite da ripristinare arriva dalla pagina (quello attivo ora) e si
             * conserva; il limite scelto dall'utente ("limit") non cambia. Finisce in run() (caricatore scollegato o 100%) o con cancelBypass().
             */
            @JavascriptInterface
            public void startBypass(int restoreLimit) {
                final IBatteryService s = service;
                Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (s == null || b == null || bypassActive()) return;
                int scale = b.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                int pct = scale > 0 ? b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) * 100 / scale : -1;
                if (!BypassRules.canStart(b.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0, pct, restoreLimit)) return;
                worker.execute(() -> {
                    try {
                        limitError = localized(s.setChargeLimit(100));
                        if (limitError.isEmpty()) {
                            Bypass.start(MainActivity.this, restoreLimit);
                            LiveService.sync(MainActivity.this);
                        }
                    } catch (Exception e) {
                        limitError = Lang.s(MainActivity.this, R.string.error) + e.getMessage();
                    }
                    writes++;
                    lastRead = 0;
                });
            }

            /** Annulla il bypass: il limite precedente torna subito. */
            @JavascriptInterface
            public void cancelBypass() {
                endBypass();
            }

            @JavascriptInterface
            public void setLimit(int percent) {
                final IBatteryService s = service;
                if (s == null || percent < 50 || percent > 100) return;
                worker.execute(() -> {
                    try {
                        limitError = localized(s.setChargeLimit(percent));
                        if (limitError.isEmpty()) {
                            getPreferences(MODE_PRIVATE).edit().putInt("limit", percent).apply();
                            Bypass.clear(MainActivity.this);
                            LiveService.sync(MainActivity.this);
                        }
                    } catch (Exception e) {
                        limitError = Lang.s(MainActivity.this, R.string.error) + e.getMessage();
                    }
                    writes++;
                    lastRead = 0;
                });
            }

            /** Legge grafico e consumi; la risposta arriva a showUsage() nella pagina. */
            @JavascriptInterface
            public void loadUsage() {
                if (loadingUsage) return;
                loadingUsage = true;
                slow.execute(() -> {
                    String json = "null";
                    try {
                        IBatteryService s = service;
                        if (s != null) json = usageJson(s.readUsage()).toString();
                    } catch (Exception e) {
                        json = "{\"error\":" + JSONObject.quote(String.valueOf(e.getMessage())) + "}";
                    } finally {
                        loadingUsage = false;
                    }
                    final String answer = json;
                    web.post(() -> web.evaluateJavascript("window.showUsage && showUsage(" + answer + ")", null));
                });
            }

            /** Informazioni sul telefono; la risposta arriva a showDevice() nella pagina. */
            @JavascriptInterface
            public void loadDevice() {
                if (loadingDevice) return;
                loadingDevice = true;
                device.execute(() -> {
                    String json;
                    try {
                        json = DeviceInfo.collect(MainActivity.this).toString();
                    } catch (Exception e) {
                        json = "{\"error\":" + JSONObject.quote(String.valueOf(e)) + "}";
                    } finally {
                        loadingDevice = false;
                    }
                    final String answer = json;
                    web.post(() -> web.evaluateJavascript("window.showDevice && showDevice(" + answer + ")", null));
                });
            }

            /** Apre la schermata "Informazioni applicazione" di Android per il pacchetto. */
            @JavascriptInterface
            public void openApp(String pkg) {
                if (pkg == null || pkg.isEmpty()) return;
                runOnUiThread(() -> {
                    try {
                        startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.fromParts("package", pkg, null)));
                    } catch (RuntimeException e) {
                        // app non più installata o schermata non disponibile: nessuna azione
                    }
                });
            }

            /** Batterie dei dispositivi Bluetooth collegati, mostrate nel widget. */
            @JavascriptInterface
            public boolean getDevices() {
                return Devices.enabled(MainActivity.this);
            }

            @JavascriptInterface
            public void setDevices(boolean on) {
                Devices.setEnabled(MainActivity.this, on);
                if (on && Build.VERSION.SDK_INT >= 31 && !Devices.allowed(MainActivity.this)) {
                    runOnUiThread(() -> MainActivity.this.requestPermissions(new String[]{BLUETOOTH}, 2));
                }
                BatteryWidget.updateAll(MainActivity.this);
            }

            @JavascriptInterface
            public String devicesInfo() {
                return Devices.describe(MainActivity.this);
            }

            /** Aggiornamento del widget in tempo reale (servizio in primo piano). */
            @JavascriptInterface
            public boolean getLive() {
                return LiveService.enabled(MainActivity.this);
            }

            @JavascriptInterface
            public void setLive(boolean on) {
                LiveService.setEnabled(MainActivity.this, on);
            }

            /** Lingua in uso (it, en, de, es o fr): la pagina la chiede all'avvio. */
            @JavascriptInterface
            public String getLang() {
                return Lang.get(MainActivity.this);
            }

            /** Scelta salvata: "auto" (segue il telefono) o una lingua. Serve al selettore in Dettagli. */
            @JavascriptInterface
            public String getLangPref() {
                return Lang.pref(MainActivity.this);
            }

            /** Cambia lingua: aggiorna widget e notifica e ricarica la pagina, riaprendo Dettagli. */
            @JavascriptInterface
            public void setLang(String lang) {
                if (!"auto".equals(lang) && !Lang.supported(lang)) return;
                Lang.set(MainActivity.this, lang);
                Devices.invalidate();
                BatteryWidget.updateAll(MainActivity.this);
                LiveService.sync(MainActivity.this);
                runOnUiThread(() -> web.loadUrl(page() + "#dettagli"));
            }

            /** Tema scelto: "auto", "light", "dark", "amoled", "dynamic", "newspaper" (Giornale), "dieselpunk", "pixel", "sunset" (Tramonto) o "glass" (Vetro liquido). */
            @JavascriptInterface
            public String getTheme() {
                return Theme.get(MainActivity.this);
            }

            @JavascriptInterface
            public void setTheme(String theme) {
                if (theme == null || !Theme.valid(theme)) return;
                Theme.set(MainActivity.this, theme);
                runOnUiThread(MainActivity.this::applyChrome);
                BatteryWidget.updateAll(MainActivity.this);
            }

            /** La pagina chiede di leggere l'inclinazione del telefono (solo mentre il manometro Dieselpunk gira) o di smettere. */
            @JavascriptInterface
            public void setTilt(boolean on) {
                tiltWanted = on;
                runOnUiThread(() -> syncTilt());
            }

            /** Fotogrammi al secondo del labirinto del tema Pixel: 30 (predefinito) o 60. */
            @JavascriptInterface
            public int getPixelFps() {
                return Theme.pixelFps(MainActivity.this);
            }

            @JavascriptInterface
            public void setPixelFps(int fps) {
                Theme.setPixelFps(MainActivity.this, fps);
            }

            /** Vero se ora Android è in modalità scura (o il tema fisso è scuro): il Giornale sceglie da qui carta bianca o nera. */
            @JavascriptInterface
            public boolean isNight() {
                return Theme.night(MainActivity.this);
            }

            /** Vero da Android 12: sotto, il tema Dinamico ripiega su chiaro o scuro di sistema (e la pagina lo scrive). */
            @JavascriptInterface
            public boolean dynamicSupported() {
                return Build.VERSION.SDK_INT >= DynamicColors.MIN_SDK;
            }

            /** Colori del tema Dinamico in JSON (variabili CSS); stringa vuota se non ci sono: la pagina ripiega su chiaro o scuro. */
            @JavascriptInterface
            public String getDynamicColors() {
                DynamicColors.Result r = dynamicColors();
                return r == null ? "" : r.json();
            }

            /**
             * Feedback aptico di uno slider della pagina: la pagina lo chiede solo quando è l'utente a cambiare il valore.
             * Tick leggero, un po' più forte a 0, 50 e 100 (SliderHaptics); non cambia niente negli slider.
             */
            @JavascriptInterface
            public void sliderHaptic(int value, int min, int max, boolean percent) {
                runOnUiThread(() -> SliderHaptics.perform(web, value, min, max, percent));
            }

            /** Card "Sostieni il progetto": apre nel browser uno dei due indirizzi fissi (SupportLinks); un id sconosciuto non fa niente. */
            @JavascriptInterface
            public void openSupport(String id) {
                String url = SupportLinks.url(id);
                if (url != null) openLink(url);
            }

            // ---- Aggiornamenti e novità (Dettagli > Aggiornamenti, finestre e promemoria in alto)

            /** Stato di aggiornamenti, novità e scaricamento, in JSON (vedi UpdateFlow.stateJson). */
            @JavascriptInterface
            public String getUpdateState() {
                return Updates.state(MainActivity.this);
            }

            /** Controllo manuale: parte subito, anche con l'automatico spento e senza i limiti di tempo. */
            @JavascriptInterface
            public void checkUpdates() {
                runOnUiThread(() -> runUpdateCheck(true));
            }

            @JavascriptInterface
            public void setAutoUpdates(boolean on) {
                Updates.setAuto(MainActivity.this, on);
                // Il controllo in secondo piano (e la notifica) seguono il controllo automatico.
                UpdateNotifier.sync(MainActivity.this);
            }

            // ---- Notifiche (Dettagli > Notifiche): avviso di carica, notifica degli aggiornamenti, riquadro del pannello rapido

            /** Impostazioni e stato delle notifiche, in JSON (vedi Alerts.json). */
            @JavascriptInterface
            public String getAlerts() {
                return Alerts.json(MainActivity.this);
            }

            /** Avviso di carica acceso o spento: il servizio in primo piano e il controllo periodico si adeguano. */
            @JavascriptInterface
            public void setChargeAlert(boolean on) {
                Alerts.setChargeOn(MainActivity.this, on);
                LiveService.sync(MainActivity.this);
                ChargeAlert.schedule(MainActivity.this);
                if (on) {
                    ChargeAlert.check(MainActivity.this);
                    runOnUiThread(() -> askNotifications(false));
                }
            }

            /** Soglia dell'avviso, 50–100 a passi di 5. */
            @JavascriptInterface
            public void setChargeThreshold(int percent) {
                Alerts.setThreshold(MainActivity.this, percent);
                ChargeAlert.check(MainActivity.this);
            }

            @JavascriptInterface
            public void setChargeSound(boolean on) {
                Alerts.setSound(MainActivity.this, on);
            }

            @JavascriptInterface
            public void setChargeVibrate(boolean on) {
                Alerts.setVibrate(MainActivity.this, on);
            }

            /** Manda subito una notifica di prova nel canale dell'avviso di carica; falso se Android non permette le notifiche. */
            @JavascriptInterface
            public boolean testChargeAlert() {
                return ChargeAlert.test(MainActivity.this);
            }

            /** Notifica di Android per gli aggiornamenti (controllo ogni ora in secondo piano). */
            @JavascriptInterface
            public void setUpdateNotify(boolean on) {
                Alerts.setUpdateOn(MainActivity.this, on);
                UpdateNotifier.sync(MainActivity.this);
                if (on) runOnUiThread(() -> askNotifications(false));
            }

            /** Permesso notifiche: lo chiede (Android 13+) oppure, se non si può più chiedere, apre le impostazioni delle notifiche dell'app. */
            @JavascriptInterface
            public void requestNotifications() {
                runOnUiThread(() -> askNotifications(true));
            }

            /** Android 13+: propone di aggiungere il riquadro al pannello rapido. */
            @JavascriptInterface
            public void addTile() {
                runOnUiThread(MainActivity.this::addTileService);
            }

            /** Dopo una notifica di aggiornamento: vero una sola volta, la pagina apre la finestra dell'aggiornamento. */
            @JavascriptInterface
            public boolean takeOpenUpdate() {
                boolean v = openUpdate;
                openUpdate = false;
                return v;
            }

            /** Scarica l'aggiornamento nella cache dell'app (indirizzo scelto e controllato da Java, mai dalla pagina). */
            @JavascriptInterface
            public void startUpdate() {
                Installer.start(MainActivity.this, Updates.latest(MainActivity.this), Updates.apkUrl(MainActivity.this),
                        Updates.apkSize(MainActivity.this));
            }

            /** Annulla scaricamento o installazione e torna allo stato iniziale. */
            @JavascriptInterface
            public void cancelUpdate() {
                Installer.cancel(MainActivity.this);
            }

            /** Avvia l'installazione dell'APK già scaricato. */
            @JavascriptInterface
            public void installUpdate() {
                runOnUiThread(() -> Installer.install(MainActivity.this));
            }

            /** Apre la schermata di Android "Installa app sconosciute" per Voltly. */
            @JavascriptInterface
            public void openInstallSettings() {
                runOnUiThread(() -> Installer.openSettings(MainActivity.this));
            }

            /** Ripiego: la pagina della Release su GitHub (solo se lo scaricamento nell'app fallisce di continuo o manca l'APK). */
            @JavascriptInterface
            public void openReleasePage() {
                openLink(Updates.page(MainActivity.this));
            }

            /** La pagina ha mostrato (o l'utente ha rimandato) l'avviso per questa versione: per 24 ore non si ripete. */
            @JavascriptInterface
            public void noticeShown(String version) {
                Updates.noticeShown(MainActivity.this, version == null ? "" : version);
                UpdateNotifier.cancel(MainActivity.this);
                pushUpdates();
            }

            /** La finestra delle novità è stata mostrata: se non verrà letta resta il promemoria. */
            @JavascriptInterface
            public void newsShown() {
                Updates.newsShown(MainActivity.this);
                pushUpdates();
            }

            /** "Ho capito": le novità di questa versione risultano lette. */
            @JavascriptInterface
            public void newsRead() {
                Updates.newsRead(MainActivity.this);
                pushUpdates();
            }

            /** La × di un promemoria ("news" o "update"): lo nasconde solo finché l'app resta aperta. */
            @JavascriptInterface
            public void hideReminder(String kind) {
                Updates.hide(MainActivity.this, kind == null ? "" : kind);
                pushUpdates();
            }

            /** La pagina dice se c'è una finestra aperta: serve al tasto Indietro, che la chiude invece di uscire dall'app. */
            @JavascriptInterface
            public void dialogOpen(boolean open) {
                runOnUiThread(() -> dialogState(open));
            }

            /** Opacità dello sfondo del widget, 0–100. */
            @JavascriptInterface
            public int getOpacity() {
                return getSharedPreferences(BatteryWidget.PREFS, MODE_PRIVATE)
                        .getInt("opacity", BatteryWidget.DEFAULT_OPACITY);
            }

            @JavascriptInterface
            public void setOpacity(int percent) {
                getSharedPreferences(BatteryWidget.PREFS, MODE_PRIVATE).edit()
                        .putInt("opacity", Math.max(0, Math.min(100, percent))).apply();
                BatteryWidget.updateAll(MainActivity.this);
            }

            /** Le voci scelte per la terza e la quarta posizione del widget, come "cycles,health". */
            @JavascriptInterface
            public String getWidgetSlots() {
                SharedPreferences p = getSharedPreferences(BatteryWidget.PREFS, MODE_PRIVATE);
                return WidgetSlots.normalize(p.getString("slot3", null), WidgetSlots.DEFAULT_3) + ","
                        + WidgetSlots.normalize(p.getString("slot4", null), WidgetSlots.DEFAULT_4);
            }

            @JavascriptInterface
            public void setWidgetSlot(int slot, String key) {
                if ((slot != 3 && slot != 4) || !WidgetSlots.valid(key)) return;
                getSharedPreferences(BatteryWidget.PREFS, MODE_PRIVATE).edit().putString("slot" + slot, key).apply();
                BatteryWidget.updateAll(MainActivity.this);
            }

            /** Ultimi valori letti con Shizuku, da mostrare nel widget. -1 = non disponibile. */
            @JavascriptInterface
            public void cache(int cycles, int health, int limit) {
                getSharedPreferences(BatteryWidget.PREFS, MODE_PRIVATE).edit()
                        .putInt("cycles", cycles).putInt("health", health).putInt("limit", limit).apply();
                BatteryWidget.updateAll(MainActivity.this);
            }
        }, "app");
        web.loadUrl(page());
        FrameLayout root = new FrameLayout(this);
        root.addView(web, new FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT));
        if (Build.VERSION.SDK_INT >= 35) {
            // Con targetSdk 35 o più, da Android 15 la finestra va sotto barra di stato e di navigazione:
            // qui si lascia lo spazio alle barre, così la pagina resta com'era (la finestra ha già il colore di sfondo).
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsets.CONSUMED;
            });
            getWindow().setNavigationBarContrastEnforced(false);
        }
        setContentView(root);
        applyChrome();
        askPermissions();
    }

    private static final String NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";
    private static final String BLUETOOTH = "android.permission.BLUETOOTH_CONNECT";

    /** Chiede, una volta sola, le notifiche (servizio del widget) e il Bluetooth (batteria dei dispositivi). */
    private void askPermissions() {
        SharedPreferences p = getPreferences(MODE_PRIVATE);
        java.util.ArrayList<String> need = new java.util.ArrayList<>();
        SharedPreferences.Editor e = p.edit();
        if (Build.VERSION.SDK_INT >= 33 && LiveService.enabled(this) && !p.getBoolean("askedNotifications", false)
                && checkSelfPermission(NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            need.add(NOTIFICATIONS);
            e.putBoolean("askedNotifications", true);
        }
        if (Build.VERSION.SDK_INT >= 31 && Devices.enabled(this) && !p.getBoolean("askedBluetooth", false)
                && checkSelfPermission(BLUETOOTH) != PackageManager.PERMISSION_GRANTED) {
            need.add(BLUETOOTH);
            e.putBoolean("askedBluetooth", true);
        }
        if (need.isEmpty()) return;
        e.apply();
        requestPermissions(need.toArray(new String[0]), 1);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        // Appena concesso il Bluetooth, il widget mostra subito le batterie.
        Devices.invalidate();
        BatteryWidget.updateAll(this);
        // Notifiche concesse o rifiutate: la pagina aggiorna Dettagli, e se ora si può il servizio dell'avviso riparte.
        LiveService.sync(this);
        pushAlerts();
    }

    /**
     * Permesso per le notifiche (Android 13+). Con "settings" falso lo chiede soltanto, se Android lo permette ancora; con "settings"
     * vero, se non si può più chiedere (rifiutato due volte, o notifiche bloccate nelle impostazioni), apre le impostazioni delle notifiche di Voltly.
     */
    private void askNotifications(boolean settings) {
        if (Alerts.allowed(this)) {
            pushAlerts();
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            SharedPreferences p = getPreferences(MODE_PRIVATE);
            boolean asked = p.getBoolean("askedNotifications", false) || p.getBoolean("askedNotifications2", false);
            if (!asked || shouldShowRequestPermissionRationale(NOTIFICATIONS)) {
                p.edit().putBoolean("askedNotifications2", true).apply();
                requestPermissions(new String[]{NOTIFICATIONS}, 3);
                return;
            }
        }
        if (!settings) return;
        try {
            startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getPackageName()));
        } catch (RuntimeException e) {
            // schermata non disponibile: nessuna azione
        }
    }

    /** Manda alla pagina le impostazioni delle notifiche (anche il permesso, che può cambiare dalle impostazioni di Android). */
    private void pushAlerts() {
        final WebView w = web;
        if (w == null) return;
        w.post(() -> w.evaluateJavascript("window.alertsChanged && alertsChanged(" + Alerts.json(this) + ")", null));
    }

    /** Android 13+: chiede a Android di aggiungere il riquadro Voltly al pannello rapido (la scelta è dell'utente). */
    private void addTileService() {
        if (Build.VERSION.SDK_INT < 33) return;
        try {
            Tile33.add(this);
        } catch (RuntimeException e) {
            // il telefono non lo permette: l'utente può aggiungerlo a mano dal pannello rapido
        }
    }

    private static final class Tile33 {
        static void add(MainActivity a) {
            android.app.StatusBarManager m = a.getSystemService(android.app.StatusBarManager.class);
            if (m == null) return;
            m.requestAddTileService(new ComponentName(a, BatteryTile.class), Lang.s(a, R.string.tile_label),
                    android.graphics.drawable.Icon.createWithResource(a, R.drawable.ic_tile_battery), a.getMainExecutor(), r -> {
                    });
        }
    }

    /** Aperta dalla notifica di un aggiornamento: la pagina deve mostrare la finestra (vedi takeOpenUpdate). */
    private volatile boolean openUpdate;

    private void handleIntent(Intent i) {
        if (i != null && UpdateNotifier.EXTRA_UPDATE.equals(i.getStringExtra(UpdateNotifier.EXTRA))) {
            i.removeExtra(UpdateNotifier.EXTRA);
            openUpdate = true;
            UpdateNotifier.cancel(this);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
        if (web != null) web.evaluateJavascript("window.noticeTap && noticeTap()", null);
    }

    /** Accende o spegne il sensore secondo la richiesta della pagina; con l'app non in primo piano è sempre spento. */
    private void syncTilt() {
        boolean want = tiltWanted && resumed;
        if (want == tiltOn) return;
        SensorManager sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sm == null) return;
        if (want) {
            // Gravità se c'è (già pulita dal sistema), altrimenti accelerometro.
            Sensor s = sm.getDefaultSensor(Sensor.TYPE_GRAVITY);
            if (s == null) s = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (s == null) return;
            tiltOn = sm.registerListener(tiltListener, s, SensorManager.SENSOR_DELAY_GAME);
        } else {
            sm.unregisterListener(tiltListener);
            tiltOn = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        syncTilt();
        UpdateNotifier.visible = true;
        // L'app è aperta: la notifica dell'aggiornamento (se c'è) non serve più, c'è la finestra.
        UpdateNotifier.cancel(this);
        applyChrome();
        // Automatico, Dinamico e Giornale seguono Android: se nel frattempo sono cambiati sfondo o tema di Android
        // (anche con l'app in secondo piano), la pagina rilegge i colori da sola, senza ricaricarsi.
        web.evaluateJavascript("window.themeChanged && themeChanged()", null);
        LiveService.sync(this);
        // Notifiche: controllo periodico dell'avviso di carica e degli aggiornamenti (si programmano solo se accesi); la pagina rilegge
        // le impostazioni perché il permesso può essere cambiato dalle impostazioni di Android.
        ChargeAlert.schedule(this);
        ChargeAlert.check(this);
        UpdateNotifier.sync(this);
        pushAlerts();
        web.post(this);
        // Tornati da "Installa app sconosciute": se il permesso c'è e l'APK è già scaricato si può continuare senza riscaricare.
        Installer.onResume(this);
        // Controllo aggiornamenti automatico: qui, all'apertura o al ritorno in primo piano (mai dal widget o dai servizi), e in secondo piano
        // con UpdateWorker (WorkManager, circa ogni ora, per la notifica). Al massimo uno all'ora (dopo un errore, almeno 15 minuti).
        // La pagina riceve comunque lo stato: i promemoria dipendono da quello.
        pushUpdates();
        runUpdateCheck(false);
    }

    @Override
    protected void onStop() {
        // L'app esce dal primo piano: alla prossima apertura i promemoria nascosti con la × tornano (non con una rotazione o un cambio di tema).
        if (!isChangingConfigurations()) Updates.endSession(this);
        // Una richiesta di aprire la finestra dell'aggiornamento non ancora soddisfatta (nessun aggiornamento più disponibile) decade.
        openUpdate = false;
        super.onStop();
    }

    /** Controllo aggiornamenti in un thread a parte; la pagina riceve lo stato all'inizio e alla fine. */
    private void runUpdateCheck(boolean manual) {
        if (!Updates.begin(this, manual)) return;
        pushUpdates();
        final android.content.Context app = getApplicationContext();
        try {
            updater.execute(() -> {
                ReleaseInfo release = null;
                String why = null;
                try {
                    release = UpdateChecker.fetch();
                } catch (Exception e) {
                    // GitHub non risponde, risposta non valida o limite di richieste: controllo fallito (il motivo breve si mostra col manuale).
                    why = UpdateChecker.reason(e);
                }
                Updates.finish(app, release, manual, why);
                pushUpdates();
            });
        } catch (RuntimeException e) {
            Updates.abort(app);
        }
    }

    /** Manda alla pagina lo stato completo (aggiornamenti, novità, promemoria, scaricamento). Si può chiamare da qualsiasi thread. */
    private void pushUpdates() {
        final WebView w = web;
        if (w == null) return;
        w.post(() -> w.evaluateJavascript("window.updateChanged && updateChanged(" + Updates.state(this) + ")", null));
    }

    /** Solo l'avanzamento dello scaricamento: più leggero dello stato completo. */
    private void pushDownload() {
        final WebView w = web;
        if (w == null) return;
        w.post(() -> w.evaluateJavascript("window.downloadChanged && downloadChanged(" + Installer.json() + ")", null));
    }

    // ---- Tasto Indietro: con una finestra aperta (novità o aggiornamento) la chiude, altrimenti si comporta come sempre.
    private volatile boolean dialogOpen;
    private Object backCallback;

    private void dialogState(boolean open) {
        dialogOpen = open;
        if (Build.VERSION.SDK_INT >= 33) {
            if (open && backCallback == null) backCallback = Back33.register(this);
            else if (!open && backCallback != null) {
                Back33.unregister(this, backCallback);
                backCallback = null;
            }
        }
    }

    /** La pagina chiude la finestra come se fosse premuto il pulsante "Più tardi" (o "Annulla"): niente è letto, niente è installato. */
    void backToPage() {
        web.evaluateJavascript("window.onBack && onBack()", null);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (dialogOpen) backToPage();
        else super.onBackPressed();
    }

    /** Android 13 e successivi: con il gesto "Indietro" predittivo serve registrare il callback solo mentre la finestra è aperta. */
    private static final class Back33 {
        static Object register(MainActivity a) {
            android.window.OnBackInvokedCallback cb = a::backToPage;
            a.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
            return cb;
        }

        static void unregister(MainActivity a, Object cb) {
            a.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback((android.window.OnBackInvokedCallback) cb);
        }
    }

    private final Installer.Listener installListener = new Installer.Listener() {
        @Override
        public void changed(boolean full) {
            if (full) pushUpdates();
            else pushDownload();
        }

        @Override
        public void launch() {
            // Appena scaricato e controllato l'APK, l'installazione parte da sola se l'app è in primo piano; altrimenti resta "pronto".
            runOnUiThread(() -> {
                if (resumed) Installer.install(MainActivity.this);
            });
        }
    };
    private volatile boolean resumed;

    /** Apre un indirizzo con ACTION_VIEW. Se non c'è nessuna app che lo apre (o non può) non succede niente e l'app non si chiude. */
    private void openLink(String url) {
        runOnUiThread(() -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
                        .addCategory(Intent.CATEGORY_BROWSABLE));
            } catch (RuntimeException e) {
                // nessun browser disponibile
            }
        });
    }

    /**
     * Il tema di Android è cambiato (chiaro o scuro) con l'app aperta: dichiarato configChanges="uiMode" nel manifest, quindi
     * l'activity non viene ricreata e la pagina resta com'è (scheda, periodo del grafico, dati); si aggiornano solo i colori.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        applyChrome();
        if (web != null) web.evaluateJavascript("window.themeChanged && themeChanged()", null);
    }

    /** Colori di finestra, barre di sistema e sfondo della pagina secondo il tema scelto. */
    private void applyChrome() {
        boolean night = Theme.night(this);
        int bg = night ? Theme.BG_DARK : Theme.BG_LIGHT;
        // Giornale: carta avorio o carta nera, secondo il chiaro o scuro di Android.
        if (Theme.newspaper(this)) bg = night ? Theme.PAPER_DARK : Theme.PAPER_LIGHT;
        // Dieselpunk: verde petrolio scuro, sempre, e icone chiare nelle barre di sistema (solo l'app: Theme.night() resta quello di Android per il widget).
        if (Theme.dieselpunk(this)) {
            night = true;
            bg = Theme.DIESEL_BG;
        }
        // Pixel: blu notte, sempre, con icone chiare nelle barre di sistema (come il Dieselpunk, solo nell'app).
        if (Theme.pixel(this)) {
            night = true;
            bg = Theme.PIXEL_BG;
        }
        // Tramonto: viola profondo (cima della sfumatura), sempre scuro nell'app.
        if (Theme.sunset(this)) {
            night = true;
            bg = Theme.SUNSET_BG;
        }
        // Vetro liquido: azzurro chiaro, sempre chiaro nell'app (icone scure nelle barre di sistema).
        if (Theme.glass(this)) {
            night = false;
            bg = Theme.GLASS_BG;
        }
        if (Theme.dynamic(this)) {
            // Dinamico: stesso sfondo della pagina; senza colori di sistema resta chiaro o scuro di Android (già impostato sopra).
            DynamicColors.Result r = dynamicColors();
            if (r != null) {
                night = r.night;
                bg = r.bg;
            }
        }
        Window w = getWindow();
        w.setBackgroundDrawable(new ColorDrawable(bg));
        w.setStatusBarColor(bg);
        w.setNavigationBarColor(bg);
        if (web != null) web.setBackgroundColor(bg);
        // Schermata di avvio con lo stesso colore del tema (Android 13 e successivi, vale dall'apertura successiva); con gli altri temi torna a quella di sistema.
        if (Build.VERSION.SDK_INT >= 33) {
            int splash = 0;
            if (Theme.dieselpunk(this)) splash = R.style.SplashDiesel;
            else if (Theme.pixel(this)) splash = R.style.SplashPixel;
            else if (Theme.sunset(this)) splash = R.style.SplashSunset;
            else if (Theme.glass(this)) splash = R.style.SplashGlass;
            else if ("amoled".equals(Theme.get(this))) splash = R.style.SplashAmoled;
            try { getSplashScreen().setSplashScreenTheme(splash); } catch (RuntimeException ignored) { }
        }
        // Icone delle barre scure su sfondo chiaro e viceversa.
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(night ? 0 : light, light);
            }
        } else {
            View d = w.getDecorView();
            int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            d.setSystemUiVisibility(night ? d.getSystemUiVisibility() & ~light : d.getSystemUiVisibility() | light);
        }
    }

    /**
     * Colori Material You di Android 12+ (android.R.color.system_accent1/accent2/neutral1/neutral2_*), riletti a ogni richiesta:
     * se l'utente cambia sfondo o tema di sistema, alla riapertura dell'app sono quelli nuovi. Null prima di Android 12
     * o se i colori non ci sono.
     */
    private DynamicColors.Result dynamicColors() {
        return DynamicColors.forDevice(Build.VERSION.SDK_INT, (group, tone) -> getResources().getColor(SYSTEM_COLORS[group][tone], getTheme()),
                Theme.systemNight(this));
    }

    // Toni 0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000 di ogni gruppo (stesso ordine di DynamicColors).
    private static final int[][] SYSTEM_COLORS = {
            {android.R.color.system_accent1_0, android.R.color.system_accent1_10, android.R.color.system_accent1_50,
                    android.R.color.system_accent1_100, android.R.color.system_accent1_200, android.R.color.system_accent1_300,
                    android.R.color.system_accent1_400, android.R.color.system_accent1_500, android.R.color.system_accent1_600,
                    android.R.color.system_accent1_700, android.R.color.system_accent1_800, android.R.color.system_accent1_900,
                    android.R.color.system_accent1_1000},
            {android.R.color.system_accent2_0, android.R.color.system_accent2_10, android.R.color.system_accent2_50,
                    android.R.color.system_accent2_100, android.R.color.system_accent2_200, android.R.color.system_accent2_300,
                    android.R.color.system_accent2_400, android.R.color.system_accent2_500, android.R.color.system_accent2_600,
                    android.R.color.system_accent2_700, android.R.color.system_accent2_800, android.R.color.system_accent2_900,
                    android.R.color.system_accent2_1000},
            {android.R.color.system_neutral1_0, android.R.color.system_neutral1_10, android.R.color.system_neutral1_50,
                    android.R.color.system_neutral1_100, android.R.color.system_neutral1_200, android.R.color.system_neutral1_300,
                    android.R.color.system_neutral1_400, android.R.color.system_neutral1_500, android.R.color.system_neutral1_600,
                    android.R.color.system_neutral1_700, android.R.color.system_neutral1_800, android.R.color.system_neutral1_900,
                    android.R.color.system_neutral1_1000},
            {android.R.color.system_neutral2_0, android.R.color.system_neutral2_10, android.R.color.system_neutral2_50,
                    android.R.color.system_neutral2_100, android.R.color.system_neutral2_200, android.R.color.system_neutral2_300,
                    android.R.color.system_neutral2_400, android.R.color.system_neutral2_500, android.R.color.system_neutral2_600,
                    android.R.color.system_neutral2_700, android.R.color.system_neutral2_800, android.R.color.system_neutral2_900,
                    android.R.color.system_neutral2_1000},
    };

    @Override
    protected void onPause() {
        resumed = false;
        syncTilt();
        UpdateNotifier.visible = false;
        web.removeCallbacks(this);
        BatteryWidget.updateAll(this);
        BatteryWidget.schedule(this);
        super.onPause();
    }

    /** Trasforma le righe di UsageParser in JSON, aggiungendo nome e icona delle app. */
    private JSONObject usageJson(String text) throws JSONException {
        JSONObject o = new JSONObject();
        JSONArray history = new JSONArray();
        JSONArray apps = new JSONArray();
        for (String line : text.split("\n")) {
            String[] f = line.split(",", 4);
            switch (f[0]) {
                case "cap":
                    o.put("cap", Double.parseDouble(f[1]));
                    break;
                case "since":
                    o.put("since", Long.parseLong(f[1]));
                    break;
                case "h":
                    history.put(new JSONArray().put(Long.parseLong(f[1]))
                            .put(Integer.parseInt(f[2])).put(Integer.parseInt(f[3])));
                    break;
                case "u":
                    apps.put(app(Integer.parseInt(f[1]), Double.parseDouble(f[2]), f[3]));
                    break;
                case "n":
                    o.put("lines", Long.parseLong(f[1])).put("found", Integer.parseInt(f[2]));
                    break;
                case "err":
                    o.put("error", line.substring(4));
                    break;
                default:
                    break;
            }
        }
        return o.put("history", history).put("apps", apps);
    }

    private JSONObject app(int uid, double mah, String pkg) throws JSONException {
        JSONObject a = new JSONObject().put("mah", mah);
        // Gli uid bassi sono componenti di Android, non app.
        if (uid < 10000) return a.put("name", systemName(uid));
        PackageManager pm = getPackageManager();
        if (pkg.isEmpty()) {
            String[] all = pm.getPackagesForUid(uid);
            if (all != null && all.length > 0) pkg = all[0];
        }
        if (pkg.isEmpty()) return a.put("name", Lang.s(this, R.string.removed_app)).put("icon", genericIcon(pm));
        try {
            ApplicationInfo info = pm.getApplicationInfo(pkg, 0);
            a.put("name", String.valueOf(info.loadLabel(pm)));
            a.put("pkg", pkg);
            a.put("icon", icon(pm, info));
        } catch (PackageManager.NameNotFoundException | RuntimeException e) {
            // Senza QUERY_ALL_PACKAGES Android nasconde le app senza icona nel launcher, e l'app può anche essere
            // stata rimossa: si mostra il nome del pacchetto in forma leggibile e un'icona generica.
            // Il tocco prova comunque ad aprire "Informazioni applicazione" (se non si può, non succede nulla).
            a.put("name", readable(pkg));
            a.put("pkg", pkg);
            a.put("icon", genericIcon(pm));
        }
        return a;
    }

    /** "com.google.android.apps.maps" → "Google Maps": toglie il prefisso e le parole generiche. */
    static String readable(String pkg) {
        String[] parts = pkg.split("\\.");
        StringBuilder sb = new StringBuilder();
        for (int i = parts.length > 1 && parts[0].length() <= 3 ? 1 : 0; i < parts.length; i++) {
            String p = parts[i].replace('_', ' ').replace('-', ' ').trim();
            if (p.isEmpty() || p.equals("android") || p.equals("app") || p.equals("apps")) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.length() > 0 ? sb.toString() : pkg;
    }

    private String systemName(int uid) {
        switch (uid) {
            case 0: return "Kernel";
            case 1000: return Lang.s(this, R.string.android_system);
            case 1001: return Lang.s(this, R.string.phone);
            case 1002: return "Bluetooth";
            case 1010: return "Wi-Fi";
            case 1013: return Lang.s(this, R.string.media);
            case 1027: return "NFC";
            default: return Lang.s(this, R.string.system_service) + uid + ")";
        }
    }

    private String icon(PackageManager pm, ApplicationInfo info) {
        String cached = icons.get(info.packageName);
        if (cached != null) return cached;
        String data = png(info.loadIcon(pm));
        icons.put(info.packageName, data);
        return data;
    }

    /** L'icona generica di Android, per le app che non si riescono a leggere. */
    private String genericIcon(PackageManager pm) {
        String cached = icons.get("");
        if (cached != null) return cached;
        String data = png(pm.getDefaultActivityIcon());
        icons.put("", data);
        return data;
    }

    private static String png(Drawable d) {
        Bitmap b = Bitmap.createBitmap(72, 72, Bitmap.Config.ARGB_8888);
        d.setBounds(0, 0, 72, 72);
        d.draw(new Canvas(b));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        b.compress(Bitmap.CompressFormat.PNG, 100, out);
        b.recycle();
        return "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    /** Capacità di progetto in mAh (API interna di Android); 0 se non leggibile. */
    private double designCapacity() {
        try {
            Class<?> profile = Class.forName("com.android.internal.os.PowerProfile");
            Object p = profile.getConstructor(android.content.Context.class).newInstance(this);
            return (Double) profile.getMethod("getBatteryCapacity").invoke(p);
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    protected void onDestroy() {
        try {
            if (Shizuku.pingBinder()) Shizuku.unbindUserService(serviceArgs, connection, true);
        } catch (RuntimeException ignored) {
            // Shizuku si è fermato nel frattempo
        }
        worker.shutdown();
        slow.shutdown();
        device.shutdown();
        updater.shutdown();
        Installer.clearListener(installListener);
        super.onDestroy();
    }

    /** L'indirizzo della pagina, con la lingua in uso come parametro (la pagina la chiede anche al ponte). */
    private String page() {
        return "file:///android_asset/index.html?l=" + Lang.get(this);
    }

    /** I messaggi del servizio Shizuku sono in italiano: qui si traducono se serve. */
    private String localized(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        if (raw.startsWith("Errore: ")) return Lang.s(this, R.string.error) + raw.substring(8);
        if (raw.equals("Valore non valido")) return Lang.s(this, R.string.invalid_value);
        return raw;
    }

    /** Stato di Shizuku; chiede il permesso, collega il servizio e legge ogni 5 secondi. */
    private String shizuku() {
        try {
            if (!Shizuku.pingBinder()) {
                service = null;
                binding = false;
                return "off";
            }
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                if (!asked) {
                    asked = true;
                    Shizuku.requestPermission(1);
                }
                return "perm";
            }
            final IBatteryService s = service;
            if (s == null) {
                if (!binding) {
                    binding = true;
                    Shizuku.bindUserService(serviceArgs, connection);
                }
                return "wait";
            }
            long now = SystemClock.elapsedRealtime();
            if (now - lastRead >= 5000) {
                lastRead = now;
                worker.execute(() -> {
                    try {
                        dump = s.readBattery();
                    } catch (Exception e) {
                        service = null;
                    }
                });
            }
            return "ok";
        } catch (RuntimeException e) {
            return Lang.s(this, R.string.error) + e.getMessage();
        }
    }

    /** C'è un bypass attivo (il limite da ripristinare è conservato). */
    private boolean bypassActive() {
        return Bypass.active(this);
    }

    /** Fine del bypass: rimette il limite di prima. Se il servizio non c'è ancora, il bypass resta e si riprova al giro dopo. */
    private void endBypass() {
        final IBatteryService s = service;
        final int restore = Bypass.restore(this);
        if (s == null || restore < 50 || !bypassEnding.compareAndSet(false, true)) return;
        worker.execute(() -> {
            try {
                limitError = localized(s.setChargeLimit(restore));
                if (limitError.isEmpty()) {
                    Bypass.clear(MainActivity.this);
                    LiveService.sync(MainActivity.this);
                }
            } catch (Exception e) {
                limitError = Lang.s(MainActivity.this, R.string.error) + e.getMessage();
            }
            bypassEnding.set(false);
            writes++;
            lastRead = 0;
        });
    }

    @Override
    public void run() {
        Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        BatteryManager bm = getSystemService(BatteryManager.class);
        PowerManager pm = getSystemService(PowerManager.class);
        if (i != null && bypassActive()) {
            int sc = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int pc = sc > 0 ? i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) * 100 / sc : -1;
            if (BypassRules.shouldEnd(i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0, pc)) {
                endBypass();
            }
        }
        if (i != null) {
            try {
                JSONObject d = new JSONObject();
                d.put("level", i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1));
                d.put("scale", i.getIntExtra(BatteryManager.EXTRA_SCALE, -1));
                d.put("status", i.getIntExtra(BatteryManager.EXTRA_STATUS, -1));
                d.put("health", i.getIntExtra(BatteryManager.EXTRA_HEALTH, -1));
                d.put("plugged", i.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1));
                d.put("temp", i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1));
                d.put("voltage", i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1));
                d.put("tech", i.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY));
                // Disponibili da Android 14
                d.put("cycles", i.getIntExtra("android.os.extra.CYCLE_COUNT", -1));
                d.put("mode", i.getIntExtra("android.os.extra.CHARGING_STATUS", -1));
                // Extra non documentati: non tutti i telefoni li forniscono
                d.put("maxi", i.getIntExtra("max_charging_current", -1));
                d.put("maxv", i.getIntExtra("max_charging_voltage", -1));

                d.put("charge", bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER));
                d.put("inow", bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW));
                d.put("iavg", bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE));
                d.put("pct", bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY));
                d.put("eta", bm.computeChargeTimeRemaining());

                d.put("thermal", pm.getCurrentThermalStatus());
                d.put("saver", pm.isPowerSaveMode());

                d.put("design", design);
                d.put("samsung", "samsung".equalsIgnoreCase(Build.MANUFACTURER));
                d.put("limitError", limitError);
                d.put("applied", getPreferences(MODE_PRIVATE).getInt("limit", -1));
                d.put("bypass", bypassActive());
                d.put("writes", writes);
                // Segnale privato di Samsung: caricatore rapido riconosciuto
                Bundle extras = i.getExtras();
                d.put("hv", extras != null && "true".equals(String.valueOf(extras.get("hv_charger"))));
                String shizukuState = shizuku();
                d.put("shizuku", shizukuState);
                d.put("dump", "ok".equals(shizukuState) ? dump : null);
                boolean devOn = Devices.enabled(this);
                d.put("devicesOn", devOn);
                d.put("devices", devOn ? Devices.json(this) : new JSONArray());
                d.put("devicesNote", devOn ? Devices.note(this) : "");

                web.evaluateJavascript("window.update && update(" + d + ")", null);
            } catch (JSONException e) {
                throw new IllegalStateException(e);
            }
        }
        web.postDelayed(this, 1000);
    }
}
