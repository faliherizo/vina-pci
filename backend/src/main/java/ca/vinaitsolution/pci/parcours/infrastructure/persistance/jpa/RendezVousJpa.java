package ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.LocalDateTime;
import java.util.UUID;

/** Entité JPA de {@code parcours.rendez_vous} (ST-51, ADR 0009) ; patient et référence source fixés à la création. */
@Entity
@Table(schema = "parcours", name = "rendez_vous")
public class RendezVousJpa {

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

    @Column(name = "systeme_source", nullable = false, updatable = false)
    private String systemeSource;

    @Column(name = "identifiant_source", nullable = false, updatable = false)
    private String identifiantSource;

    @Column(name = "installation_id", nullable = false)
    private UUID installationId;

    @Column(nullable = false)
    private LocalDateTime debut;

    @Column
    private String clinique;

    @Column(nullable = false)
    private String statut;

    @Column(nullable = false)
    private int version;

    @Column(name = "version_signalee")
    private Integer versionSignalee;

    protected RendezVousJpa() {
    }

    public RendezVousJpa(RendezVous rendezVous) {
        RendezVous.Etat etat = rendezVous.etat();
        this.id = rendezVous.id().valeur();
        this.locataireId = rendezVous.locataire().valeur();
        this.patientId = rendezVous.origine().patient().valeur();
        this.systemeSource = rendezVous.origine().reference().systemeSource();
        this.identifiantSource = rendezVous.origine().reference().identifiant();
        this.installationId = etat.planification().installation().valeur();
        this.debut = etat.planification().debut();
        this.clinique = etat.planification().clinique().orElse(null);
        this.statut = etat.statut().name();
        this.version = etat.version();
        this.versionSignalee = etat.versionSignalee().orElse(null);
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

    public String systemeSource() {
        return systemeSource;
    }

    public String identifiantSource() {
        return identifiantSource;
    }

    public UUID installationId() {
        return installationId;
    }

    public LocalDateTime debut() {
        return debut;
    }

    public String clinique() {
        return clinique;
    }

    public String statut() {
        return statut;
    }

    public int version() {
        return version;
    }

    public Integer versionSignalee() {
        return versionSignalee;
    }
}
