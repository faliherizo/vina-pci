package ca.vinaitsolution.pci.precaution.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/** {@code fin} et {@code motifLeveeId} sont absents (null) tant que la précaution est active. */
public record PrecautionReponse(UUID id, UUID installationId, UUID typeId, UUID motifId, LocalDateTime debut, LocalDateTime fin,
                                UUID motifLeveeId) {
}
