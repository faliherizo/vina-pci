package ca.vinaitsolution.pci.eclosion.application.vue;

import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.UUID;

/** Catalogues désignés, catalogues à désigner, valeurs des catalogues désignés et règles de signal. */
public record ParametresEclosionVue(CataloguesEclosionVue designes, List<CatalogueVue> catalogues, Valeurs valeurs,
                                    List<Regle> regles) {

    public ParametresEclosionVue {
        catalogues = List.copyOf(catalogues);
        regles = List.copyOf(regles);
    }

    public record Valeurs(List<ValeurCatalogueVue> categories, List<ValeurCatalogueVue> agents, List<ValeurCatalogueVue> mesures,
                          List<ValeurCatalogueVue> programmes) {

        public Valeurs {
            categories = List.copyOf(categories);
            agents = List.copyOf(agents);
            mesures = List.copyOf(mesures);
            programmes = List.copyOf(programmes);
        }
    }

    public record Regle(UUID programmeId, int seuil, int fenetreJours) {
    }
}
