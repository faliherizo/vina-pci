package ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Repère « tout marquer comme lu » d'un utilisateur (ST-32, R-3) : avance seulement. */
@Entity
@Table(schema = "notification", name = "repere_lecture")
@IdClass(RepereLectureJpa.Cle.class)
public class RepereLectureJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private String sujet;

    @Column(name = "lu_jusqua", nullable = false)
    private Instant luJusqua;

    /** Clé composée. */
    public record Cle(UUID locataireId, String sujet) implements Serializable {
    }

    protected RepereLectureJpa() {
    }

    public RepereLectureJpa(Cle cle, Instant luJusqua) {
        this.locataireId = cle.locataireId();
        this.sujet = cle.sujet();
        this.luJusqua = luJusqua;
    }

    /** Le repère ne recule jamais (horloges de deux requêtes concurrentes). */
    public void avancer(Instant le) {
        if (le.isAfter(luJusqua)) {
            luJusqua = le;
        }
    }

    public Instant luJusqua() {
        return luJusqua;
    }
}
