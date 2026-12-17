package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Entité JPA de {@code surveillance.definition} et de ses versions ordonnées (ADR 0009). */
@Entity
@Table(schema = "surveillance", name = "definition")
public class DefinitionJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(nullable = false, updatable = false)
    private String code;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String libelles;

    @Column(name = "programme_id", nullable = false)
    private UUID programmeId;

    @Column(name = "est_publiee", nullable = false)
    private boolean estPubliee;

    @ElementCollection
    @CollectionTable(schema = "surveillance", name = "version_definition", joinColumns = @JoinColumn(name = "definition_id"))
    @OrderColumn(name = "rang")
    private List<VersionDefinitionJpa> versions = new ArrayList<>();

    protected DefinitionJpa() {
    }

    public DefinitionJpa(Entete entete, List<VersionDefinitionJpa> versions) {
        this.id = entete.id();
        this.locataireId = entete.locataireId();
        this.code = entete.code();
        this.libelles = entete.libelles();
        this.programmeId = entete.programmeId();
        this.estPubliee = entete.estPubliee();
        this.versions = new ArrayList<>(versions);
    }

    /** Colonnes de la définition ; {@code estPubliee} : au moins une version publiée (filtre de l'évaluation). */
    public record Entete(UUID id, UUID locataireId, String code, String libelles, UUID programmeId, boolean estPubliee) {
    }

    public UUID id() {
        return id;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public String code() {
        return code;
    }

    public String libelles() {
        return libelles;
    }

    public UUID programmeId() {
        return programmeId;
    }

    public List<VersionDefinitionJpa> versions() {
        return List.copyOf(versions);
    }
}
