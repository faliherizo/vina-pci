package ca.vinaitsolution.pci.organisation.api.dto;

import java.util.UUID;

/** {@code clienteleId} (ST-36 b) est absent (null) tant qu'aucune clientèle n'est attribuée à l'unité. */
public record UniteReponse(UUID id, UUID installationId, String code, String nom, UUID clienteleId) {
}
