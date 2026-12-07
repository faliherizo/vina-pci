package ca.vinaitsolution.pci.precaution.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * {@code fin} et {@code motifLeveeId} sont absents (null) tant que la précaution est active ; {@code patientId} : dossier d'origine
 * (vue consolidée, ST-38 b) ; {@code origine} nulle : saisie dans la plateforme, ou reprise sans notes ni prélèvement (ST-54).
 */
public record PrecautionReponse(UUID id, UUID patientId, UUID installationId, UUID typeId, UUID motifId, LocalDateTime debut, LocalDateTime fin,
                                UUID motifLeveeId, OriginePrecautionReponse origine) {
}
