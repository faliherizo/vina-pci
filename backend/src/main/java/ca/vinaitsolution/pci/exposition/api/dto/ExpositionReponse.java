package ca.vinaitsolution.pci.exposition.api.dto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/** Exposition d'un patient ; {@code fin} nulle : en place. */
public record ExpositionReponse(UUID id, UUID typeId, UUID installationId, LocalDateTime debut, LocalDateTime fin, String provenance,
                                String declarePar, Instant declareLe) {
}
