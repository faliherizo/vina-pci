package ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.util.UUID;

/** Entité JPA de {@code soutien.consultation_capture} : trace d'une lecture de la capture par l'éditeur (ADR 0060). */
@Entity
@Table(schema = "soutien", name = "consultation_capture")
public class ConsultationCaptureJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "billet_id", nullable = false, updatable = false)
    private UUID billetId;

    @Column(nullable = false, updatable = false)
    private String operateur;

    @Column(name = "consultee_le", nullable = false, updatable = false)
    private Instant consulteeLe;

    protected ConsultationCaptureJpa() {
    }

    public ConsultationCaptureJpa(Trace trace) {
        this.id = trace.id();
        this.locataireId = trace.locataireId();
        this.billetId = trace.billetId();
        this.operateur = trace.operateur();
        this.consulteeLe = trace.consulteeLe();
    }

    public Instant consulteeLe() {
        return consulteeLe;
    }

    /** Qui a lu quelle capture, et quand. */
    public record Trace(UUID id, UUID locataireId, UUID billetId, String operateur, Instant consulteeLe) {
    }
}
