package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.util.UUID;

/** Entité JPA de {@code surveillance.decision_cas} : décision en ajout seul (ST-02, règle 3 ; EF-018). */
@Entity
@Table(schema = "surveillance", name = "decision_cas")
public class DecisionCasJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "cas_id", nullable = false, updatable = false)
    private UUID casId;

    @Column(name = "etat_depart", nullable = false, updatable = false)
    private UUID etatDepart;

    @Column(name = "etat_arrivee", nullable = false, updatable = false)
    private UUID etatArrivee;

    @Column(name = "motif_id", nullable = false, updatable = false)
    private UUID motifId;

    @Column(nullable = false, updatable = false)
    private String auteur;

    @Column(name = "decide_le", nullable = false, updatable = false)
    private Instant decideLe;

    @Column(name = "definition_id", updatable = false)
    private UUID definitionId;

    @Column(name = "numero_version", updatable = false)
    private Integer numeroVersion;

    protected DecisionCasJpa() {
    }

    public DecisionCasJpa(LocataireId locataire, DecisionCas decision) {
        this.id = decision.id().valeur();
        this.locataireId = locataire.valeur();
        this.casId = decision.cas().valeur();
        this.etatDepart = decision.transition().depart().valeur();
        this.etatArrivee = decision.transition().arrivee().valeur();
        this.motifId = decision.motivation().motif().valeur();
        this.auteur = decision.motivation().auteur().sujet();
        this.decideLe = decision.motivation().decideLe();
        this.definitionId = decision.application().map(application -> application.definition().valeur()).orElse(null);
        this.numeroVersion = decision.application().map(application -> application.numeroVersion()).orElse(null);
    }

    public UUID id() {
        return id;
    }

    public UUID etatDepart() {
        return etatDepart;
    }

    public UUID etatArrivee() {
        return etatArrivee;
    }

    public UUID motifId() {
        return motifId;
    }

    public String auteur() {
        return auteur;
    }

    public Instant decideLe() {
        return decideLe;
    }

    public Integer numeroVersion() {
        return numeroVersion;
    }
}
