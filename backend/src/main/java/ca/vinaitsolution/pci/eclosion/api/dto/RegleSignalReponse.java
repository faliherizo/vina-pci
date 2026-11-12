package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.UUID;

/** Règle de signal en vigueur. */
public record RegleSignalReponse(UUID programmeId, int seuil, int fenetreJours) {
}
