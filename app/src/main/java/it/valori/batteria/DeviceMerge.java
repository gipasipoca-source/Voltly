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

    /** Il tipo "cuffie" (come Devices.AUDIO). */
    static final int AUDIO = 1;

    /**
     * Le voci da tenere e il livello di ciascuna. Si uniscono due voci dello stesso tipo se hanno lo stesso
     * livello, oppure se sono cuffie e una ha il nome di fabbrica "Galaxy ..." e l'altra un nome scelto
     * dall'utente (Android elenca così gli stessi auricolari, con livelli di sinistro e destro diversi):
     * resta una voce col nome scelto dall'utente e il livello più basso. Risultato: coppie {indice, livello}.
     */
    static List<int[]> keep(String[] names, int[] levels, int[] kinds) {
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            int same = -1;
            for (int j = 0; j < out.size(); j++) {
                int o = out.get(j)[0];
                boolean sameLevel = levels[o] == levels[i];
                boolean pair = kinds[i] == AUDIO && factoryName(names[o]) != factoryName(names[i]);
                if (kinds[o] == kinds[i] && (sameLevel || pair)) {
                    same = j;
                    break;
                }
            }
            if (same < 0) {
                out.add(new int[]{i, levels[i]});
            } else {
                int[] e = out.get(same);
                int low = Math.min(e[1], levels[i]);
                int idx = factoryName(names[e[0]]) && !factoryName(names[i]) ? i : e[0];
                out.set(same, new int[]{idx, low});
            }
        }
        return out;
    }
}
