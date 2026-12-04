package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Nombre de cas d'un séjour (vide : sans séjour) ayant débuté ce jour, pour la ventilation par unité (ST-36 b). */
public record CompteSejourJourVue(Optional<UUID> sejourId, LocalDate debut, long cas) {
}
