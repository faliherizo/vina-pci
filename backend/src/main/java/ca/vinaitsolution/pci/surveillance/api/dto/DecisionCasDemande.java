package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.UUID;

/** Décision sur un cas : version lue (CA-4), état d'arrivée et motif. L'auteur est le sujet du jeton. */
public record DecisionCasDemande(Integer version, UUID etatId, UUID motifId) {
}
