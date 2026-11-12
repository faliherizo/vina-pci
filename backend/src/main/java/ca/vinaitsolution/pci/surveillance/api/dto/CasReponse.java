package ca.vinaitsolution.pci.surveillance.api.dto;

import java.time.Instant;
import java.util.UUID;

/** {@code installationId} absent (null) pour un prélèvement hors séjour. */
public record CasReponse(UUID id, UUID patientId, UUID installationId, UUID definitionId, int numeroVersion, UUID resultatId,
                         Instant detecteLe) {
}
