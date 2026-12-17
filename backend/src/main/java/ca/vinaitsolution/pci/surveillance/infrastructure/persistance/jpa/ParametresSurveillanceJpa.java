package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * Entité JPA de {@code surveillance.parametres} : une ligne par tenant, clé = tenant. Les règles du workflow (état initial,
 * transitions) sont du JSON typé, sérialisé par le mappeur.
 */
@Entity
@Table(schema = "surveillance", name = "parametres")
public class ParametresSurveillanceJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(name = "catalogue_programmes_id")
    private UUID catalogueProgrammesId;

    @Column(name = "catalogue_etats_id")
    private UUID catalogueEtatsId;

    @Column(name = "catalogue_motifs_id")
    private UUID catalogueMotifsId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "regles_workflow")
    private String reglesWorkflow;

    @Column(name = "seuil_nosocomial_heures")
    private Integer seuilNosocomialHeures;

    /** Catalogues désignés (nuls : aucun) et règles sérialisées (nulles : aucune). */
    public record Colonnes(UUID catalogueProgrammesId, UUID catalogueEtatsId, UUID catalogueMotifsId, String reglesWorkflow) {
    }

    protected ParametresSurveillanceJpa() {
    }

    public ParametresSurveillanceJpa(UUID locataireId, Colonnes colonnes) {
        this.locataireId = locataireId;
        this.catalogueProgrammesId = colonnes.catalogueProgrammesId();
        this.catalogueEtatsId = colonnes.catalogueEtatsId();
        this.catalogueMotifsId = colonnes.catalogueMotifsId();
        this.reglesWorkflow = colonnes.reglesWorkflow();
    }

    /** Seuil d'acquisition nosocomiale (ST-17) ; nul : aucun. Rend l'enregistrement. */
    public ParametresSurveillanceJpa avecSeuil(Integer heures) {
        this.seuilNosocomialHeures = heures;
        return this;
    }

    public Integer seuilNosocomialHeures() {
        return seuilNosocomialHeures;
    }

    public Colonnes colonnes() {
        return new Colonnes(catalogueProgrammesId, catalogueEtatsId, catalogueMotifsId, reglesWorkflow);
    }
}
