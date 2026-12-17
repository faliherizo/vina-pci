package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.OrigineCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entité JPA de {@code surveillance.cas} : origine figée (détection, déclaration ou reprise — ST-49), constat corrigeable, état et version mis à
 * jour par les décisions (ST-02). Au plus un cas détecté par définition et par résultat (contrainte d'unicité).
 */
@Entity
@Table(schema = "surveillance", name = "cas")
public class CasJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "patient_id", nullable = false, updatable = false)
    private UUID patientId;

    @Column(name = "definition_id", updatable = false)
    private UUID definitionId;

    @Column(name = "numero_version", updatable = false)
    private Integer numeroVersion;

    @Column(name = "resultat_id", updatable = false)
    private UUID resultatId;

    @Column(name = "declare_par", updatable = false)
    private String declarePar;

    @Column(name = "repris_de", updatable = false)
    private String reprisDe;

    @Column(name = "signale_le", nullable = false, updatable = false)
    private Instant signaleLe;

    @Column(name = "programme_id", nullable = false)
    private UUID programmeId;

    @Column(name = "installation_id")
    private UUID installationId;

    @Column(nullable = false)
    private LocalDate debut;

    @Column(name = "etat_id")
    private UUID etatId;

    @Column(nullable = false, updatable = false)
    private String acquisition;

    @Column(name = "sejour_id", updatable = false)
    private UUID sejourId;

    @Column(nullable = false)
    private int version;

    protected CasJpa() {
    }

    public CasJpa(Cas cas) {
        this.id = cas.id().valeur();
        this.locataireId = cas.locataire().valeur();
        this.patientId = cas.identite().patient().valeur();
        this.signaleLe = cas.signalement().signaleLe();
        switch (cas.signalement().origine()) {
            case OrigineCas.Detection(Evaluation.Application application) -> {
                this.definitionId = application.definition().valeur();
                this.numeroVersion = application.numeroVersion();
                this.resultatId = application.resultat().valeur();
            }
            case OrigineCas.Declaration(var auteur) -> this.declarePar = auteur.sujet();
            case OrigineCas.Reprise(var pilote, var systeme) -> {
                this.declarePar = pilote.sujet();
                this.reprisDe = systeme;
            }
        }
        this.sejourId = cas.constat().sejour().map(SejourRef::valeur).orElse(null);
        appliquer(cas);
    }

    /** Recopie la partie modifiable du cas : constat, état et version. */
    public final void appliquer(Cas cas) {
        this.programmeId = cas.constat().programme().valeur();
        this.installationId = cas.constat().installation().map(InstallationRef::valeur).orElse(null);
        this.debut = cas.constat().debut();
        this.acquisition = cas.constat().acquisition().name();
        this.etatId = cas.suivi().etat().map(ValeurRef::valeur).orElse(null);
        this.version = cas.suivi().version();
    }

    public UUID id() {
        return id;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID patientId() {
        return patientId;
    }

    public UUID definitionId() {
        return definitionId;
    }

    public Integer numeroVersion() {
        return numeroVersion;
    }

    public UUID resultatId() {
        return resultatId;
    }

    public String declarePar() {
        return declarePar;
    }

    public String reprisDe() {
        return reprisDe;
    }

    public Instant signaleLe() {
        return signaleLe;
    }

    public UUID programmeId() {
        return programmeId;
    }

    public UUID installationId() {
        return installationId;
    }

    public LocalDate debut() {
        return debut;
    }

    public String acquisition() {
        return acquisition;
    }

    public UUID sejourId() {
        return sejourId;
    }

    public UUID etatId() {
        return etatId;
    }

    public int version() {
        return version;
    }
}
