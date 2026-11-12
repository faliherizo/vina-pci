package ca.vinaitsolution.pci.surveillance.application.vue;

import java.util.List;

/** Un cas et l'historique de ses décisions, de la plus ancienne à la plus récente (CA-8). */
public record CasDetailVue(CasVue cas, List<DecisionCasVue> decisions) {

    public CasDetailVue {
        decisions = List.copyOf(decisions);
    }
}
