package ca.vinaitsolution.pci.analytique.application.vue;

import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;

/** Valeurs proposées aux formules : programmes et états (surveillance), types d'exposition (ST-03 bis). */
public record ParametresAnalytiqueVue(List<ValeurCatalogueVue> programmes, List<ValeurCatalogueVue> etats,
                                      List<ValeurCatalogueVue> typesExposition) {

    public ParametresAnalytiqueVue {
        programmes = List.copyOf(programmes);
        etats = List.copyOf(etats);
        typesExposition = List.copyOf(typesExposition);
    }
}
