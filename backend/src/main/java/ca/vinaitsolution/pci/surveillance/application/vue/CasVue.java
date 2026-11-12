package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Cas candidat : patient, installation éventuelle, définition et version appliquées, résultat source. */
public record CasVue(UUID id, UUID patientId, Optional<UUID> installationId, Origine origine, Instant detecteLe) {

    public record Origine(UUID definitionId, int numeroVersion, UUID resultatId) {
    }
}
