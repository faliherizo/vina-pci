package ca.vinaitsolution.pci.exposition.application.vue;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/** Saisie d'une exposition (règle 1) ; une valeur absente est refusée sur son champ. */
public record SaisieExpositionVue(Optional<UUID> type, Optional<UUID> installation, Optional<LocalDateTime> debut) {
}
