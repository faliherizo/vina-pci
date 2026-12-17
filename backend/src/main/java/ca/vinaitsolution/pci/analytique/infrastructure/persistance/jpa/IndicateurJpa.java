package ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/** Entité JPA de {@code analytique.indicateur} : code figé ; formule, version et signature révisables ; JSON typé par le mappeur. */
@Entity
@Table(schema = "analytique", name = "indicateur")
public class IndicateurJpa {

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

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String etats;

    @Column(nullable = false)
    private String denominateur;

    @Column(name = "type_exposition_id")
    private UUID typeExpositionId;

    @Column(nullable = false)
    private int multiplicateur;

    @Column(nullable = false)
    private int version;

    @Column(name = "signe_par", nullable = false)
    private String signePar;

    @Column(name = "signe_le", nullable = false)
    private Instant signeLe;

    protected IndicateurJpa() {
    }

    /** Identité et libellés (figés à la création). */
    public record Identite(UUID id, UUID locataireId, String code, String libelles) {
    }

    /** Formule, version et signature (révisables). */
    public record Revision(Formule formule, int version, String signePar, Instant signeLe) {
    }

    /** Colonnes de la formule ; états en JSON. */
    public record Formule(UUID programmeId, String etats, String denominateur, UUID typeExpositionId, int multiplicateur) {
    }

    public IndicateurJpa(Identite identite, Revision revision) {
        this.id = identite.id();
        this.locataireId = identite.locataireId();
        this.code = identite.code();
        this.libelles = identite.libelles();
        appliquer(revision);
    }

    public final void appliquer(Revision revision) {
        this.programmeId = revision.formule().programmeId();
        this.etats = revision.formule().etats();
        this.denominateur = revision.formule().denominateur();
        this.typeExpositionId = revision.formule().typeExpositionId();
        this.multiplicateur = revision.formule().multiplicateur();
        this.version = revision.version();
        this.signePar = revision.signePar();
        this.signeLe = revision.signeLe();
    }

    public Identite identite() {
        return new Identite(id, locataireId, code, libelles);
    }

    public Revision revision() {
        return new Revision(new Formule(programmeId, etats, denominateur, typeExpositionId, multiplicateur), version, signePar, signeLe);
    }
}
