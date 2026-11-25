package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Entité JPA de {@code mortalite.deces} : constat et déclaration figés, retrait renseigné une seule fois (règle 2). */
@Entity
@Table(schema = "mortalite", name = "deces")
public class DecesJpa {

    @Id
    private UUID id;

    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "patient_id", nullable = false, updatable = false)
    private UUID patientId;

    @Column(name = "installation_id", nullable = false, updatable = false)
    private UUID installationId;

    @Column(name = "date_deces", nullable = false, updatable = false)
    private LocalDate dateDeces;

    @Column(nullable = false, updatable = false)
    private String cause;

    @Column(nullable = false, updatable = false)
    private String imputabilite;

    @Column(name = "declare_par", nullable = false, updatable = false)
    private String declarePar;

    @Column(name = "declare_le", nullable = false, updatable = false)
    private Instant declareLe;

    @Column(name = "retire_par")
    private String retirePar;

    @Column(name = "retire_le")
    private Instant retireLe;

    protected DecesJpa() {
    }

    public DecesJpa(Deces deces) {
        this.id = deces.id().valeur();
        this.locataireId = deces.locataire().valeur();
        this.patientId = deces.patient().valeur();
        this.installationId = deces.constat().installation().valeur();
        this.dateDeces = deces.constat().date();
        this.cause = deces.constat().cause().texte();
        this.imputabilite = deces.constat().imputabilite().name();
        this.declarePar = deces.declaration().auteur().sujet();
        this.declareLe = deces.declaration().le();
        appliquer(deces);
    }

    /** Recopie le retrait, seule partie modifiable. */
    public final void appliquer(Deces deces) {
        deces.retrait().ifPresent(retrait -> {
            this.retirePar = retrait.auteur().sujet();
            this.retireLe = retrait.le();
        });
    }

    public UUID getId() {
        return id;
    }

    public UUID getLocataireId() {
        return locataireId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public UUID getInstallationId() {
        return installationId;
    }

    public LocalDate getDateDeces() {
        return dateDeces;
    }

    public String getCause() {
        return cause;
    }

    public String getImputabilite() {
        return imputabilite;
    }

    public String getDeclarePar() {
        return declarePar;
    }

    public Instant getDeclareLe() {
        return declareLe;
    }

    public String getRetirePar() {
        return retirePar;
    }

    public Instant getRetireLe() {
        return retireLe;
    }
}
