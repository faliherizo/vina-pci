package ca.vinaitsolution.pci.surveillance.application.vue;

import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Catalogue des programmes désigné, catalogues à désigner et valeurs proposées aux définitions et aux critères. */
public record ParametresSurveillanceVue(Optional<UUID> catalogueProgrammesId, List<CatalogueVue> catalogues, Valeurs valeurs) {

    public ParametresSurveillanceVue {
        catalogues = List.copyOf(catalogues);
    }

    /** Programmes (catalogue désigné ici), organismes et spécimens (catalogues désignés par le laboratoire). */
    public record Valeurs(List<ValeurCatalogueVue> programmes, List<ValeurCatalogueVue> organismes,
                          List<ValeurCatalogueVue> specimens) {

        public Valeurs {
            programmes = List.copyOf(programmes);
            organismes = List.copyOf(organismes);
            specimens = List.copyOf(specimens);
        }
    }
}
