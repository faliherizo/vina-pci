package ca.vinaitsolution.pci.exposition.application.vue;

import java.util.List;
import java.util.UUID;

/** Demande d'attribution (ST-21) : type d'exposition des interventions, axe, cas. */
public record AttributionInterventionsVue(UUID typeId, AxeInterventionVue axe, List<CasAttribuableVue> cas) {

    public AttributionInterventionsVue {
        cas = List.copyOf(cas);
    }
}
