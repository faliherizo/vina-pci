package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.UUID;

/** Cas d'une installation (EF-007). */
public record VentilationReponse(UUID installationId, long cas) {
}
