package ca.vinaitsolution.pci.patient.application.vue;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Fusion vue depuis la fiche d'un des deux dossiers ; défusion présente si la fusion a été défaite. */
public record FusionVue(UUID id, UUID survivantId, UUID absorbeId, String origine, Instant appliqueeLe, Optional<DefusionVue> defusion) {

    /** Défusion : qui, quand, pourquoi. */
    public record DefusionVue(String par, Instant le, String motif) {
    }
}
