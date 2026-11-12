package ca.vinaitsolution.pci.eclosion.application.vue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Saisie de l'ouverture d'une éclosion (règle 4) ; une valeur absente est refusée sur son champ. */
public record SaisieEclosionVue(Optional<String> numero, Optional<UUID> categorie, Optional<UUID> agent, Optional<LocalDate> debut) {
}
