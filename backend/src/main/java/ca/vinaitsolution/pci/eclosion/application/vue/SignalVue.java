package ca.vinaitsolution.pci.eclosion.application.vue;

import java.util.List;
import java.util.UUID;

/** Signal de regroupement proposé à l'investigation (CA-1) : règle, installation, cas non rattachés. */
public record SignalVue(UUID programmeId, Regle regle, UUID installationId, List<UUID> cas) {

    public SignalVue {
        cas = List.copyOf(cas);
    }

    public record Regle(int seuil, int fenetreJours) {
    }
}
