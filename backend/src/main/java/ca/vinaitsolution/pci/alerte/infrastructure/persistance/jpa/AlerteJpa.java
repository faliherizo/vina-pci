package ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/** Entité JPA de {@code alerte.alerte} : émission figée, accusé renseigné une seule fois (CA-3). */
@Entity
@Table(schema = "alerte", name = "alerte")
public class AlerteJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "portage_id", nullable = false, updatable = false)
    private UUID portageId;

    @Column(name = "patient_id", nullable = false, updatable = false)
    private UUID patientId;

    @Column(name = "agent_id", nullable = false, updatable = false)
    private UUID agentId;

    @Column(name = "sejour_id", nullable = false, updatable = false)
    private UUID sejourId;

    @Column(name = "installation_id", nullable = false, updatable = false)
    private UUID installationId;

    @Column(nullable = false, updatable = false)
    private String nature;

    @Column(nullable = false, updatable = false)
    private LocalDateTime moment;

    @Column(name = "emise_le", nullable = false, updatable = false)
    private Instant emiseLe;

    @Column(name = "accuse_par")
    private String accusePar;

    @Column(name = "accuse_le")
    private Instant accuseLe;

    protected AlerteJpa() {
    }

    public AlerteJpa(Alerte alerte) {
        this.id = alerte.id().valeur();
        this.locataireId = alerte.locataire().valeur();
        this.portageId = alerte.origine().portage().valeur();
        this.patientId = alerte.origine().patient().valeur();
        this.agentId = alerte.origine().agent().valeur();
        this.sejourId = alerte.mouvement().sejour().valeur();
        this.installationId = alerte.mouvement().installation().valeur();
        this.nature = alerte.mouvement().nature();
        this.moment = alerte.mouvement().moment();
        this.emiseLe = alerte.emiseLe();
        appliquer(alerte);
    }

    /** Recopie l'accusé, seule partie modifiable. */
    public final void appliquer(Alerte alerte) {
        alerte.accuse().ifPresent(accuse -> {
            this.accusePar = accuse.auteur().sujet();
            this.accuseLe = accuse.le();
        });
    }

    public UUID id() {
        return id;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID portageId() {
        return portageId;
    }

    public UUID patientId() {
        return patientId;
    }

    public UUID agentId() {
        return agentId;
    }

    public UUID sejourId() {
        return sejourId;
    }

    public UUID installationId() {
        return installationId;
    }

    public String nature() {
        return nature;
    }

    public LocalDateTime moment() {
        return moment;
    }

    public Instant emiseLe() {
        return emiseLe;
    }

    public String accusePar() {
        return accusePar;
    }

    public Instant accuseLe() {
        return accuseLe;
    }
}
