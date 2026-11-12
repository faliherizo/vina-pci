package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.List;
import java.util.UUID;

/** Signal de regroupement proposé à l'investigation (CA-1). */
public record SignalReponse(UUID programmeId, int seuil, int fenetreJours, UUID installationId, List<UUID> cas) {
}
