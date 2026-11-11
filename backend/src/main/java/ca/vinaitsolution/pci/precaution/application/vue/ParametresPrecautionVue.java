package ca.vinaitsolution.pci.precaution.application.vue;

import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Désignations du tenant, catalogues à désigner (référentiel borné) et valeurs des catalogues désignés (libellés, choix). */
public record ParametresPrecautionVue(Designations designations, List<CatalogueVue> catalogues, Valeurs valeurs) {

    public ParametresPrecautionVue {
        catalogues = List.copyOf(catalogues);
    }

    public record Designations(Optional<UUID> types, Optional<UUID> motifs, Optional<UUID> motifsLevee) {
    }

    /** Valeurs de chaque catalogue désigné, retirées comprises (pour libeller l'historique). */
    public record Valeurs(List<ValeurCatalogueVue> types, List<ValeurCatalogueVue> motifs, List<ValeurCatalogueVue> motifsLevee) {

        public Valeurs {
            types = List.copyOf(types);
            motifs = List.copyOf(motifs);
            motifsLevee = List.copyOf(motifsLevee);
        }
    }
}
