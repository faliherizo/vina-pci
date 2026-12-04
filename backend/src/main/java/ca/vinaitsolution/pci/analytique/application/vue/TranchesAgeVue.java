package ca.vinaitsolution.pci.analytique.application.vue;

import java.util.List;

/** Bornes inférieures des tranches d'âge du tenant (ST-36 b) ; vide : aucune tranche définie. */
public record TranchesAgeVue(List<Integer> bornes) {

    public TranchesAgeVue {
        bornes = List.copyOf(bornes);
    }
}
