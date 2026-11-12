package ca.vinaitsolution.pci.exposition.application.vue;

import java.util.Optional;
import java.util.UUID;

/** Mode de dénombrement saisi pour un type (règle 3). */
public record DenombrementVue(Optional<UUID> type, Optional<String> mode) {
}
