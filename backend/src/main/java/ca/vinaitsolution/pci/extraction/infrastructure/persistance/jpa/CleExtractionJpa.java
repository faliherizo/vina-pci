package ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Clé d'extraction (ST-45) : émission immuable ; révocation et dernière utilisation seules modifiables. */
@Entity
@Table(schema = "extraction", name = "cle_extraction")
@IdClass(CleExtractionJpa.Cle.class)
public class CleExtractionJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String proprietaire;

    @Column(nullable = false, updatable = false)
    private String libelle;

    @Column(nullable = false, updatable = false)
    private String empreinte;

    @Column(name = "emise_le", nullable = false, updatable = false)
    private Instant emiseLe;

    @Column(name = "expire_le", nullable = false, updatable = false)
    private Instant expireLe;

    @Column(name = "revoquee_le")
    private Instant revoqueeLe;

    @Column(name = "derniere_utilisation")
    private Instant derniereUtilisation;

    /** Clé composée. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    /** Colonnes fixées à l'émission. */
    public record Emission(String proprietaire, String libelle, String empreinte, Instant emiseLe, Instant expireLe) {
    }

    protected CleExtractionJpa() {
    }

    public CleExtractionJpa(Cle cle, Emission emission) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.proprietaire = emission.proprietaire();
        this.libelle = emission.libelle();
        this.empreinte = emission.empreinte();
        this.emiseLe = emission.emiseLe();
        this.expireLe = emission.expireLe();
    }

    public void consigner(Instant revoqueeLe, Instant derniereUtilisation) {
        this.revoqueeLe = revoqueeLe;
        this.derniereUtilisation = derniereUtilisation;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID id() {
        return id;
    }

    public Emission emission() {
        return new Emission(proprietaire, libelle, empreinte, emiseLe, expireLe);
    }

    public Instant revoqueeLe() {
        return revoqueeLe;
    }

    public Instant derniereUtilisation() {
        return derniereUtilisation;
    }
}
