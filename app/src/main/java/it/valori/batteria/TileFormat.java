package it.valori.batteria;

import java.util.Locale;

/** Testi del riquadro del pannello rapido, in Java puro (provati a parte). */
final class TileFormat {
    private TileFormat() {
    }

    /** Titolo del riquadro: la percentuale ("–" se non è leggibile). */
    static String label(int level) {
        return level < 0 ? "–" : level + "%";
    }

    /** Titolo del riquadro: solo la temperatura ("–" se non è leggibile). */
    static String tempLabel(String temp) {
        return temp == null || temp.isEmpty() ? "–" : temp;
    }

    /** Temperatura con il formato della lingua (virgola in italiano), per esempio "28,4 °C"; stringa vuota se manca. */
    static String temp(int tenths, boolean known, Locale locale) {
        if (!known) return "";
        return String.format(locale, "%.1f °C", tenths / 10f);
    }

    /** Sotto il titolo: stato e temperatura, per esempio "In carica · 28,4 °C". */
    static String subtitle(String state, String temp) {
        if (temp == null || temp.isEmpty()) return state;
        if (state == null || state.isEmpty()) return temp;
        return state + " · " + temp;
    }
}
