package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.TypeCritere;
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

/** Entité JPA de {@code surveillance.evaluation} : trace en ajout seul (règle 3). */
@Entity
@Table(schema = "surveillance", name = "evaluation")
public class EvaluationJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "definition_id", nullable = false, updatable = false)
    private UUID definitionId;

    @Column(name = "numero_version", nullable = false, updatable = false)
    private int numeroVersion;

    @Column(name = "resultat_id", nullable = false, updatable = false)
    private UUID resultatId;

    @Column(name = "est_satisfaite", nullable = false, updatable = false)
    private boolean estSatisfaite;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "criteres_satisfaits", nullable = false, updatable = false)
    private String[] criteresSatisfaits;

    @Column(name = "evalue_le", nullable = false, updatable = false)
    private Instant evalueLe;

    protected EvaluationJpa() {
    }

    public EvaluationJpa(LocataireId locataire, Evaluation evaluation) {
        this.id = evaluation.id().valeur();
        this.locataireId = locataire.valeur();
        this.definitionId = evaluation.application().definition().valeur();
        this.numeroVersion = evaluation.application().numeroVersion();
        this.resultatId = evaluation.application().resultat().valeur();
        this.estSatisfaite = evaluation.estSatisfaite();
        this.criteresSatisfaits = evaluation.criteresSatisfaits().stream().map(TypeCritere::name).toArray(String[]::new);
        this.evalueLe = evaluation.evalueLe();
    }

    public boolean estSatisfaite() {
        return estSatisfaite;
    }

    public String[] criteresSatisfaits() {
        return criteresSatisfaits.clone();
    }
}
