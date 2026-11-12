package ca.vinaitsolution.pci.alerte.application.vue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Saisie d'un portage (ST-05, règle 5) ; une valeur absente est refusée sur son champ. */
public record SaisiePortageVue(Optional<UUID> agent, Optional<LocalDate> debut, Optional<UUID> cas) {
}
