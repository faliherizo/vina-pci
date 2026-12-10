package ca.vinaitsolution.pci.soutien.api.dto;

import java.util.Map;

/** Synthèse de la file (ST-68, CA-4) : ouverts par priorité (P1 à P4), en retard. */
public record SyntheseBilletsReponse(Map<String, Long> ouvertsParPriorite, long enRetard) {

    public SyntheseBilletsReponse {
        ouvertsParPriorite = Map.copyOf(ouvertsParPriorite);
    }
}
