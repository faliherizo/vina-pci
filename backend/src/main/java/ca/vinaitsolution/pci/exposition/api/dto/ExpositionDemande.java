package ca.vinaitsolution.pci.exposition.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/** Déclaration d'une exposition. Ni tenant, ni auteur, ni provenance acceptés du client. */
public record ExpositionDemande(UUID typeId, UUID installationId, LocalDateTime debut, String chirurgienCode, String chirurgienNom,
                                String typeChirurgie) {
}
