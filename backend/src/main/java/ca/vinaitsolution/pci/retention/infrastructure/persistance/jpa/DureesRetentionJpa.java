package ca.vinaitsolution.pci.retention.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Politique du tenant : objet JSON catégorie → jours. */
@Entity
@Table(schema = "retention", name = "politique")
public class DureesRetentionJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String durees;

    protected DureesRetentionJpa() {
    }

    public DureesRetentionJpa(UUID locataireId, String durees) {
        this.locataireId = locataireId;
        this.durees = durees;
    }

    public String durees() {
        return durees;
    }
}
