package ca.vinaitsolution.pci.retention.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Politique du tenant : objets JSON catégorie → jours, durées actives et d'archivage (MT-08 c). */
@Entity
@Table(schema = "retention", name = "politique")
public class DureesRetentionJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String durees;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String archivages;

    protected DureesRetentionJpa() {
    }

    public DureesRetentionJpa(UUID locataireId, String durees, String archivages) {
        this.locataireId = locataireId;
        this.durees = durees;
        this.archivages = archivages;
    }

    public String archivages() {
        return archivages;
    }

    public String durees() {
        return durees;
    }
}
