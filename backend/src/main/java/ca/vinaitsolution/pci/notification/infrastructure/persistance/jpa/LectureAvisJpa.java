package ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Lecture d'un avis par un utilisateur (ST-32, R-3). */
@Entity
@Table(schema = "notification", name = "avis_lecture")
@IdClass(LectureAvisJpa.Cle.class)
public class LectureAvisJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    @Column(name = "avis_id")
    private UUID avisId;

    @Id
    private String sujet;

    @Column(name = "lu_le", nullable = false, updatable = false)
    private Instant luLe;

    /** Clé composée : un lecteur lit un avis au plus une fois. */
    public record Cle(UUID locataireId, UUID avisId, String sujet) implements Serializable {
    }

    protected LectureAvisJpa() {
    }

    public LectureAvisJpa(Cle cle, Instant luLe) {
        this.locataireId = cle.locataireId();
        this.avisId = cle.avisId();
        this.sujet = cle.sujet();
        this.luLe = luLe;
    }
}
