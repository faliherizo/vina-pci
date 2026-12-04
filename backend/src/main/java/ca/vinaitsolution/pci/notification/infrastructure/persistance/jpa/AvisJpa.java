package ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Avis dans l'application (ST-32) : immuable une fois émis. */
@Entity
@Table(schema = "notification", name = "avis")
@IdClass(AvisJpa.Cle.class)
public class AvisJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String type;

    @Column(name = "emis_le", nullable = false, updatable = false)
    private Instant emisLe;

    /** Clé composée. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    protected AvisJpa() {
    }

    public AvisJpa(Cle cle, String type, Instant emisLe) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.type = type;
        this.emisLe = emisLe;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID id() {
        return id;
    }

    public String type() {
        return type;
    }

    public Instant emisLe() {
        return emisLe;
    }
}
