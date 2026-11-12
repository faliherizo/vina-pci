package ca.vinaitsolution.pci.exposition.application.vue;

import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Catalogue désigné, catalogues à désigner, types proposés et modes de dénombrement. */
public record ParametresExpositionVue(Optional<UUID> catalogueTypesId, List<CatalogueVue> catalogues, List<ValeurCatalogueVue> types,
                                      List<Denombrement> denombrements) {

    public ParametresExpositionVue {
        catalogues = List.copyOf(catalogues);
        types = List.copyOf(types);
        denombrements = List.copyOf(denombrements);
    }

    public record Denombrement(UUID typeId, String mode) {
    }
}
