package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Provenance;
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
 * Entité JPA de {@code mortalite.deces} : identité et déclaration figées ; constat, provenance et dernière modification recopiés à
 * chaque mise à jour (ST-34) ; retrait renseigné une seule fois (règle 2 de ST-22).
 */
@Entity
@Table(schema = "mortalite", name = "deces")
public class DecesJpa {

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

    @Column(name = "installation_id", nullable = false, updatable = false)
    private UUID installationId;

    @Column(name = "date_deces", nullable = false)
    private LocalDate dateDeces;

    @Column
    private String cause;

    @Column(nullable = false)
    private String imputabilite;

    @Column(name = "origine_date", nullable = false)
    private String origineDate;

    @Column(name = "origine_cause")
    private String origineCause;

    @Column(name = "date_saisie_remplacee")
    private LocalDate dateSaisieRemplacee;

    @Column(name = "declare_par", nullable = false, updatable = false)
    private String declarePar;

    @Column(name = "declare_le", nullable = false, updatable = false)
    private Instant declareLe;

    @Column(name = "modifie_par")
    private String modifiePar;

    @Column(name = "modifie_le")
    private Instant modifieLe;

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
        this.declarePar = deces.declaration().auteur().sujet();
        this.declareLe = deces.declaration().le();
        appliquer(deces);
    }

    /** Recopie le constat, la provenance, la dernière modification et le retrait, seules parties modifiables. */
    public final void appliquer(Deces deces) {
        this.dateDeces = deces.constat().date();
        this.cause = deces.constat().cause().map(Cause::texte).orElse(null);
        this.imputabilite = deces.constat().imputabilite().name();
        this.origineDate = deces.origine().date().name();
        this.origineCause = deces.origine().cause().map(Provenance::name).orElse(null);
        this.dateSaisieRemplacee = deces.origine().dateSaisieRemplacee().orElse(null);
        deces.modification().ifPresent(modification -> {
            this.modifiePar = modification.auteur().sujet();
            this.modifieLe = modification.le();
        });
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

    public String getOrigineDate() {
        return origineDate;
    }

    public String getOrigineCause() {
        return origineCause;
    }

    public LocalDate getDateSaisieRemplacee() {
        return dateSaisieRemplacee;
    }

    public String getDeclarePar() {
        return declarePar;
    }

    public Instant getDeclareLe() {
        return declareLe;
    }

    public String getModifiePar() {
        return modifiePar;
    }

    public Instant getModifieLe() {
        return modifieLe;
    }

    public String getRetirePar() {
        return retirePar;
    }

    public Instant getRetireLe() {
        return retireLe;
    }
}
