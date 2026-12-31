package it.valori.batteria;

/**
 * Inclinazione del telefono per il riflesso del vetro del tema Dieselpunk (Java puro, provato con una prova a parte).
 *
 * Il sensore dà la gravità negli assi del telefono (x a destra, y in alto, in m/s²). La pagina vuole (x, y) lungo lo schermo come
 * lo si vede, da -1 a 1: x positivo con il lato destro alzato, y positivo con il lato alto alzato. Con lo schermo ruotato gli assi si scambiano.
 */
final class Tilt {
    static final float G = 9.80665f;
    /** Al massimo un invio alla pagina ogni 40 ms (25 al secondo): basta per un riflesso e non pesa. */
    static final long MIN_GAP_MS = 40;

    private Tilt() {
    }

    /**
     * @param rotation 0, 1, 2, 3 come Surface.ROTATION_0/90/180/270
     * @return {x, y} lungo lo schermo, ciascuno limitato a [-1, 1]
     */
    static float[] screen(float ax, float ay, int rotation) {
        float sx, sy;
        switch (rotation) {
            case 1:
                sx = -ay;
                sy = ax;
                break;
            case 2:
                sx = -ax;
                sy = -ay;
                break;
            case 3:
                sx = ay;
                sy = -ax;
                break;
            default:
                sx = ax;
                sy = ay;
        }
        return new float[]{clamp(sx / G), clamp(sy / G)};
    }

    /** Vero se è passato abbastanza tempo dall'ultimo invio. */
    static boolean due(long lastMs, long nowMs) {
        return nowMs - lastMs >= MIN_GAP_MS;
    }

    private static float clamp(float v) {
        return v < -1f ? -1f : v > 1f ? 1f : v;
    }
}
