package ca.vinaitsolution.pci.exposition.application.vue;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/** Exposition d'un patient ; {@code fin} vide : en place. */
public record ExpositionVue(UUID id, UUID patientId, Lieu lieu, Periode periode, Trace trace, Precisions precisions) {

    public record Lieu(UUID typeId, UUID installationId) {
    }

    public record Periode(LocalDateTime debut, Optional<LocalDateTime> fin) {
    }

    public record Trace(String provenance, String declarePar, Instant declareLe) {
    }

    /** Précisions d'intervention (ST-21) : chirurgien et type de chirurgie, chacun facultatif. */
    public record Precisions(Optional<String> chirurgienCode, Optional<String> chirurgienNom, Optional<String> typeChirurgie) {

        public static final Precisions AUCUNE = new Precisions(Optional.empty(), Optional.empty(), Optional.empty());
    }
}
