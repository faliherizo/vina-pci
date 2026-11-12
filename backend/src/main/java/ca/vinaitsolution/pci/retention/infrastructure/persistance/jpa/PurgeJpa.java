package ca.vinaitsolution.pci.retention.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Purge consignée : clé (tenant, identifiant), ajout seul. */
@Entity
@Table(schema = "retention", name = "purge")
@IdClass(PurgeJpa.Cle.class)
public class PurgeJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false)
    private String categorie;

    @Column(nullable = false)
    private Instant avant;

    @Column(nullable = false)
    private int detruites;

    @Column(name = "executee_le", nullable = false)
    private Instant executeeLe;

    /** Clé composée. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    /** Catégorie, date limite et nombre détruit. */
    public record Bilan(String categorie, Instant avant, int detruites) {
    }

    protected PurgeJpa() {
    }

    public PurgeJpa(Cle cle, Bilan bilan, Instant executeeLe) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.categorie = bilan.categorie();
        this.avant = bilan.avant();
        this.detruites = bilan.detruites();
        this.executeeLe = executeeLe;
    }

    public UUID id() {
        return id;
    }

    public String categorie() {
        return categorie;
    }

    public Instant avant() {
        return avant;
    }

    public int detruites() {
        return detruites;
    }

    public Instant executeeLe() {
        return executeeLe;
    }
}
