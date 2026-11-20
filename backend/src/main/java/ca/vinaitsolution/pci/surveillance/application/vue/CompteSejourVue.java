package ca.vinaitsolution.pci.surveillance.application.vue;

import java.util.Optional;
import java.util.UUID;

/** Nombre de cas rattachés à un séjour, ou sans séjour (vide), pour les taux ventilés (ST-16 b, règle 10). */
public record CompteSejourVue(Optional<UUID> sejourId, long cas) {
}
