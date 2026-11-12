package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.UUID;

/** Règle de signal saisie (règle 6) ; une valeur absente est refusée. */
public record RegleSignalDemande(UUID programmeId, Integer seuil, Integer fenetreJours) {
}
