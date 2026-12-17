package ca.vinaitsolution.pci.exposition.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Entité JPA de {@code exposition.parametres} : une ligne par tenant ; modes de dénombrement en JSON typé. */
@Entity
@Table(schema = "exposition", name = "parametres")
public class ParametresExpositionJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(name = "catalogue_types_id")
    private UUID catalogueTypesId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String denombrements;

    protected ParametresExpositionJpa() {
    }

    public ParametresExpositionJpa(UUID locataireId, UUID catalogueTypesId, String denombrements) {
        this.locataireId = locataireId;
        this.catalogueTypesId = catalogueTypesId;
        this.denombrements = denombrements;
    }

    public UUID catalogueTypesId() {
        return catalogueTypesId;
    }

    public String denombrements() {
        return denombrements;
    }
}
