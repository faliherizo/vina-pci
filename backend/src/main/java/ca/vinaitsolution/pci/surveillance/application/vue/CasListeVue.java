package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Ligne de la liste des cas exportable (ST-08) : identifiants internes seulement ; l'identité est lue ailleurs, sous contrôle. */
public record CasListeVue(UUID casId, UUID patientId, Optional<UUID> installationId, LocalDate debut, Optional<UUID> etatId) {
}
