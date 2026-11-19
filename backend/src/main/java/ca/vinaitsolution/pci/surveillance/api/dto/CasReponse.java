package ca.vinaitsolution.pci.surveillance.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Cas de surveillance (ST-02, ST-03). {@code installationId} nul : prélèvement hors séjour ; {@code detection} nulle : cas
 * déclaré par {@code declarePar} ; {@code etatId} nul : état initial du workflow ; {@code version} à rappeler à toute écriture.
 */
public record CasReponse(UUID id, UUID patientId, UUID programmeId, UUID installationId, LocalDate debut, Instant signaleLe,
                         DetectionReponse detection, String declarePar, UUID etatId, int version, String acquisition) {

    public record DetectionReponse(UUID definitionId, int numeroVersion, UUID resultatId) {
    }
}
