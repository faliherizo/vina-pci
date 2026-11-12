package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Saisie d'un cas déclaré ou corrigé (ST-02, règle 7) ; une valeur absente est refusée sur son champ. */
public record SaisieCasVue(Optional<UUID> programme, Optional<UUID> installation, Optional<LocalDate> debut) {
}
