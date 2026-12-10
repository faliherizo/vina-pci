package ca.vinaitsolution.pci.soutien.application.vue;

import java.util.Map;

/** Synthèse de la file (ST-68, CA-4) : billets ouverts par priorité (P1 à P4, zéro compris), billets en retard. */
public record SyntheseBilletsVue(Map<String, Long> ouvertsParPriorite, long enRetard) {

    public SyntheseBilletsVue {
        ouvertsParPriorite = Map.copyOf(ouvertsParPriorite);
    }
}
