package it.valori.batteria;

import java.util.ArrayList;
import java.util.List;

/**
 * Unisce i doppioni dei dispositivi Bluetooth (Java puro): Android a volte elenca le stesse cuffie
 * come due dispositivi associati, con nomi diversi e lo stesso livello. Due voci dello stesso tipo e
 * con lo stesso livello diventano una sola; si tiene il nome scelto dall'utente, cioè quello che
 * non è il nome di fabbrica "Galaxy ..."; a parità, il primo.
 */
final class DeviceMerge {
    private DeviceMerge() {
    }

    /** Un nome di fabbrica Samsung (per esempio "Galaxy Buds4 Pro"). */
    static boolean factoryName(String name) {
        return name != null && name.startsWith("Galaxy ");
    }

    /** Restituisce gli indici delle voci da tenere, nell'ordine di arrivo. */
    static List<Integer> keep(String[] names, int[] levels, int[] kinds) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            int same = -1;
            for (int j = 0; j < out.size(); j++) {
                int o = out.get(j);
                if (kinds[o] == kinds[i] && levels[o] == levels[i]) {
                    same = j;
                    break;
                }
            }
            if (same < 0) out.add(i);
            else if (factoryName(names[out.get(same)]) && !factoryName(names[i])) out.set(same, i);
        }
        return out;
    }
}
