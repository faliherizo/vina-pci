package ca.vinaitsolution.pci.referentiel.application.vue;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Valeur telle que listée et publiée aux autres modules ; « en vigueur » est évaluée au jour demandé. */
public record ValeurCatalogueVue(UUID id, UUID catalogueId, String code, Map<String, String> libelles, int ordre,
                                 LocalDate effetDu, Optional<LocalDate> effetAu, boolean estEnVigueur) {

    public ValeurCatalogueVue {
        libelles = Map.copyOf(libelles);
    }
}
