package ca.vinaitsolution.pci.exposition.api.dto;

import java.util.UUID;

/** Mode de dénombrement d'un type. */
public record DenombrementReponse(UUID typeId, String mode) {
}
