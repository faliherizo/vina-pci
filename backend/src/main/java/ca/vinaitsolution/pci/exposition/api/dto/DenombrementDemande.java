package ca.vinaitsolution.pci.exposition.api.dto;

import java.util.UUID;

/** Mode de dénombrement d'un type : JOURS ou EVENEMENTS. */
public record DenombrementDemande(UUID typeId, String mode) {
}
