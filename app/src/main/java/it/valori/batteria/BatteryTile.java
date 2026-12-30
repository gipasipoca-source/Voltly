package it.valori.batteria;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Icon;
import android.os.BatteryManager;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Riquadro del pannello rapido: percentuale (titolo), stato di carica e temperatura (sotto il titolo); attivo mentre il caricatore
 * è collegato. Si aggiorna mentre il pannello è aperto (ascolta la batteria solo in quel momento); toccarlo apre l'app.
 * I testi sono in TileFormat (provati a parte).
 */
public class BatteryTile extends TileService {
    private static final int[] ICONS = {R.drawable.ic_tile_battery_bolt, R.drawable.ic_tile_battery_1, R.drawable.ic_tile_battery_2,
            R.drawable.ic_tile_battery_3, R.drawable.ic_tile_battery_4, R.drawable.ic_tile_battery_5};
    private boolean listening;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            update(intent);
        }
    };

    @Override
    public void onStartListening() {
        super.onStartListening();
        IntentFilter f = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent sticky = Build.VERSION.SDK_INT >= 33 ? registerReceiver(receiver, f, Context.RECEIVER_NOT_EXPORTED)
                : registerReceiver(receiver, f);
        listening = true;
        update(sticky);
    }

    @Override
    public void onStopListening() {
        if (listening) {
            try {
                unregisterReceiver(receiver);
            } catch (RuntimeException ignored) {
                // già tolto
            }
            listening = false;
        }
        super.onStopListening();
    }

    @Override
    public void onTileAdded() {
        super.onTileAdded();
        update(registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED)));
    }

    private void update(Intent b) {
        Tile tile = getQsTile();
        if (tile == null || b == null) return;
        boolean plugged = b.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
        String temp = TileFormat.temp(b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0), b.hasExtra(BatteryManager.EXTRA_TEMPERATURE),
                Lang.locale(this));
        tile.setLabel(TileFormat.tempLabel(temp));
        tile.setSubtitle(null);
        // icona in stile One UI: batteria col livello che segue la carica, con il fulmine se il caricatore è collegato
        try {
            tile.setIcon(Icon.createWithResource(this, ICONS[TileFormat.iconStep(b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
                    b.getIntExtra(BatteryManager.EXTRA_SCALE, 100), plugged)]));
        } catch (RuntimeException ignored) {
            // resta l'icona del manifest
        }
        tile.setState(plugged ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onClick() {
        final Intent open = new Intent(this, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        final Runnable go = () -> {
            try {
                if (Build.VERSION.SDK_INT >= 34) {
                    startActivityAndCollapse(PendingIntent.getActivity(this, 4, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
                } else {
                    startActivityAndCollapse(open);
                }
            } catch (RuntimeException e) {
                // il telefono non permette di aprire l'app da qui: nessuna azione
            }
        };
        if (isLocked()) unlockAndRun(go);
        else go.run();
    }
}
