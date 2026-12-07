package ca.vinaitsolution.pci.alerte.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Portage ; {@code fin} nulle : actif ; {@code patientId} : dossier d'origine (vue consolidée, ST-38 b) ; {@code origine} nulle : saisi
 * dans la plateforme, ou repris sans notes ni prélèvement (ST-54).
 */
public record PortageReponse(UUID id, UUID patientId, UUID agentId, LocalDate debut, UUID casId, String declarePar, Instant declareLe,
                             LocalDate fin, UUID motifFinId, OriginePortageReponse origine) {
}
