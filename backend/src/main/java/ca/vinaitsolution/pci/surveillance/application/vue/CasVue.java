package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Cas de surveillance (ST-02, ST-03) : patient, constat, origine et suivi. Un {@code etatId} vide signifie « état initial du
 * workflow en vigueur » ; {@code version} est à rappeler à toute décision ou correction.
 */
public record CasVue(UUID id, UUID patientId, Constat constat, Origine origine, Suivi suivi) {

    /** Programme, installation, date de début et acquisition (NOSOCOMIALE, COMMUNAUTAIRE, INDETERMINEE ; ST-17). */
    public record Constat(UUID programmeId, Optional<UUID> installationId, LocalDate debut, String acquisition) {
    }

    /**
     * Détection (définition, version, résultat), déclaration (auteur) ou reprise (pilote dans {@code declarePar}, système source dans
     * {@code reprisDe} — ST-49), et moment du signalement.
     */
    public record Origine(Optional<Detection> detection, Optional<String> declarePar, Optional<String> reprisDe, Instant signaleLe) {
    }

    public record Detection(UUID definitionId, int numeroVersion, UUID resultatId) {
    }

    public record Suivi(Optional<UUID> etatId, int version) {
    }
}
