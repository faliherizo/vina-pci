package ca.vinaitsolution.pci.retention.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * Document de l'archive (MT-08 c, ADR 0031), en lecture seule : seules les routines d'archivage l'écrivent, l'API ne fait que lire.
 * Le contenu (renseignements de santé possibles) n'est chargé que pour un document demandé.
 */
@Entity
@Immutable
@Table(schema = "archive", name = "document")
@IdClass(DocumentArchiveJpa.Cle.class)
public class DocumentArchiveJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false)
    private String famille;

    @Column(nullable = false)
    private String categorie;

    @Column(name = "source_id", nullable = false)
    private UUID sourceId;

    @Column(name = "reference_le", nullable = false)
    private Instant referenceLe;

    @Column(name = "archive_le", nullable = false)
    private Instant archiveLe;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String contenu;

    protected DocumentArchiveJpa() {
        // Requis par JPA.
    }

    public UUID id() {
        return id;
    }

    public String famille() {
        return famille;
    }

    public String categorie() {
        return categorie;
    }

    public UUID sourceId() {
        return sourceId;
    }

    public Instant referenceLe() {
        return referenceLe;
    }

    public Instant archiveLe() {
        return archiveLe;
    }

    public String contenu() {
        return contenu;
    }

    /** Clé composée (tenant, identifiant). */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }
}
