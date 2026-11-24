package ca.vinaitsolution.pci.evenement.application.vue;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/** Ligne du détail du rapport (ST-19, règle 3) : moment, installation, valeur du champ, patient par son identifiant technique (aucun nom). */
public record EvenementRapporteVue(UUID evenement, UUID patientId, UUID installationId, LocalDateTime moment, Optional<String> valeur) {
}
