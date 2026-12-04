package ca.vinaitsolution.pci.patient.api.dto;

import java.time.Instant;
import java.util.UUID;

/** Fusion vue depuis la fiche d'un des deux dossiers ; {@code defusion} absente tant que la fusion est active. */
public record FusionReponse(UUID id, UUID survivantId, UUID absorbeId, String origine, Instant appliqueeLe, boolean active,
                            DefusionReponse defusion) {

    /** Défusion : qui, quand, pourquoi. */
    public record DefusionReponse(String par, Instant le, String motif) {
    }
}
