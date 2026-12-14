package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.util.UUID;

/**
 * Entité JPA de {@code referentiel.catalogue} (ST-70 c, ADR 0039) : le code n'est jamais réécrit, le rôle applicatif n'a le droit
 * de modifier que la colonne des libellés (document JSON).
 */
@Entity
@Table(schema = "referentiel", name = "catalogue")
@IdClass(CatalogueJpa.Cle.class)
public class CatalogueJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String code;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String libelles;

    /** Clé (tenant, identifiant), partagée par les tables du référentiel. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    protected CatalogueJpa() {
    }

    public CatalogueJpa(Cle cle, String code, String libelles) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.code = code;
        this.libelles = libelles;
    }

    public void renommer(String nouveauxLibelles) {
        this.libelles = nouveauxLibelles;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID id() {
        return id;
    }

    public String code() {
        return code;
    }

    public String libelles() {
        return libelles;
    }
}
