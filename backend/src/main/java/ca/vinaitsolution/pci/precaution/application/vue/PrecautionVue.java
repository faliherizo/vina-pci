package ca.vinaitsolution.pci.precaution.application.vue;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/** Précaution d'un patient : valeurs du tenant par identifiant ; levée absente tant qu'elle est active. */
public record PrecautionVue(UUID id, UUID patientId, UUID installationId, UUID typeId, UUID motifId, LocalDateTime debut,
                            Optional<LeveeVue> levee) {

    public record LeveeVue(LocalDateTime fin, UUID motifLeveeId) {
    }
}
