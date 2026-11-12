package ca.vinaitsolution.pci.alerte.application.vue;

import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Catalogues désignés, catalogues à désigner, et valeurs des catalogues désignés (agents, motifs de fin). */
public record ParametresAlerteVue(Optional<UUID> catalogueAgentsId, Optional<UUID> catalogueMotifsFinId, List<CatalogueVue> catalogues,
                                  Valeurs valeurs) {

    public ParametresAlerteVue {
        catalogues = List.copyOf(catalogues);
    }

    public record Valeurs(List<ValeurCatalogueVue> agents, List<ValeurCatalogueVue> motifsFin) {

        public Valeurs {
            agents = List.copyOf(agents);
            motifsFin = List.copyOf(motifsFin);
        }
    }
}
