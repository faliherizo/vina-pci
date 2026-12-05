package ca.vinaitsolution.pci.exposition.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Déclaration d'une exposition. Ni tenant, ni auteur, ni provenance acceptés du client ; le chirurgien est l'identifiant d'une valeur
 * du catalogue des chirurgiens du tenant, jamais un nom (ST-37).
 */
public record ExpositionDemande(UUID typeId, UUID installationId, LocalDateTime debut, UUID chirurgienId, String typeChirurgie) {
}
