package ca.vinaitsolution.pci.alerte.api.dto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/** Alerte porteur, sans donnée nominative (règle 3) ; {@code accuseLe} nul : en attente. */
public record AlerteReponse(UUID id, UUID portageId, UUID patientId, UUID agentId, UUID installationId, String nature,
                            LocalDateTime moment, Instant emiseLe, String accusePar, Instant accuseLe) {
}
