package ca.vinaitsolution.pci.surveillance.api.dto;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Déclaration ({@code patientId} exigé) ou correction ({@code version} exigée, {@code patientId} ignoré) d'un cas (ST-02). Aucun
 * état, auteur ni tenant n'est accepté du client.
 */
public record SaisieCasDemande(UUID patientId, Integer version, UUID programmeId, UUID installationId, LocalDate debut) {
}
