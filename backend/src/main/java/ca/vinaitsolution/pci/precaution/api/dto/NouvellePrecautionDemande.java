package ca.vinaitsolution.pci.precaution.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/** Champs absents (null) refusés sur leur champ (400). */
public record NouvellePrecautionDemande(UUID installationId, UUID typeId, UUID motifId, LocalDateTime debut) {
}
