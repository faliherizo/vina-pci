package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entité JPA de {@code referentiel.correspondance_code} (ST-70 c) : l'index unique partiel (PostgreSQL) ou filtré (SQL Server) des
 * correspondances non fermées tranche les créations concurrentes ; seule la fin d'effet se modifie, par une fermeture conditionnelle.
 */
@Entity
@Table(schema = "referentiel", name = "correspondance_code")
@IdClass(CatalogueJpa.Cle.class)
public class CorrespondanceJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(name = "catalogue_id", nullable = false, updatable = false)
    private UUID catalogueId;

    @Column(name = "systeme_source", nullable = false, updatable = false)
    private String systemeSource;

    @Column(name = "code_source", nullable = false, updatable = false)
    private String codeSource;

    @Column(name = "valeur_catalogue_id", nullable = false, updatable = false)
    private UUID valeurCatalogueId;

    @Column(name = "effet_du", nullable = false, updatable = false)
    private LocalDate effetDu;

    @Column(name = "effet_au")
    private LocalDate effetAu;

    /** Origine (système et code source) et cible de la correspondance. */
    public record Lien(UUID catalogueId, String systemeSource, String codeSource, UUID valeurCatalogueId) {
    }

    protected CorrespondanceJpa() {
    }

    public CorrespondanceJpa(CatalogueJpa.Cle cle, Lien lien, LocalDate effetDu, LocalDate effetAu) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.catalogueId = lien.catalogueId();
        this.systemeSource = lien.systemeSource();
        this.codeSource = lien.codeSource();
        this.valeurCatalogueId = lien.valeurCatalogueId();
        this.effetDu = effetDu;
        this.effetAu = effetAu;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID id() {
        return id;
    }

    public UUID catalogueId() {
        return catalogueId;
    }

    public String systemeSource() {
        return systemeSource;
    }

    public String codeSource() {
        return codeSource;
    }

    public UUID valeurCatalogueId() {
        return valeurCatalogueId;
    }

    public LocalDate effetDu() {
        return effetDu;
    }

    public LocalDate effetAu() {
        return effetAu;
    }
}
