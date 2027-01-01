package it.valori.batteria;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.webkit.WebView;

/**
 * Parte per prima quando nasce il processo. Crea subito un WebView che non si vede: così il motore di Chrome
 * si carica mentre Android prepara la finestra, e quando MainActivity crea il suo WebView lo trova già pronto.
 * Dopo qualche secondo il WebView di riscaldamento si libera (il motore resta caricato nel processo).
 */
public class VoltlyApp extends Application {
    private WebView warm;

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            warm = new WebView(this);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try { if (warm != null) warm.destroy(); } catch (RuntimeException ignored) { }
                warm = null;
            }, 15000);
        } catch (RuntimeException ignored) { }
    }
}
