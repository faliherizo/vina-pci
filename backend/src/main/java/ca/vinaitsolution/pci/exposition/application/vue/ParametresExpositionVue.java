package ca.vinaitsolution.pci.exposition.application.vue;

import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Catalogue désigné, catalogues à désigner, types proposés et modes de dénombrement ; catalogue des chirurgiens désigné dans le
 * référentiel et ses valeurs (ST-37).
 */
public record ParametresExpositionVue(Optional<UUID> catalogueTypesId, List<CatalogueVue> catalogues, List<ValeurCatalogueVue> types,
                                      List<Denombrement> denombrements, Chirurgiens chirurgiens) {

    public ParametresExpositionVue {
        catalogues = List.copyOf(catalogues);
        types = List.copyOf(types);
        denombrements = List.copyOf(denombrements);
    }

    public record Denombrement(UUID typeId, String mode) {
    }

    /** Catalogue des chirurgiens (rôle {@code exposition.chirurgien}) et ses valeurs, retirées comprises ; aucun : liste vide. */
    public record Chirurgiens(Optional<UUID> catalogueId, List<ValeurCatalogueVue> valeurs) {

        public Chirurgiens {
            valeurs = List.copyOf(valeurs);
        }
    }
}
