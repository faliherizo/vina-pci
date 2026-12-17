package ca.vinaitsolution.pci.exposition.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/** Entité JPA de {@code exposition.exposition} : déclaration figée, retrait renseigné une seule fois (règle 2). */
@Entity
@Table(schema = "exposition", name = "exposition")
public class ExpositionJpa {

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

    @Column(name = "type_id", nullable = false, updatable = false)
    private UUID typeId;

    @Column(name = "installation_id", nullable = false, updatable = false)
    private UUID installationId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime debut;

    @Column(nullable = false, updatable = false)
    private String provenance;

    @Column(name = "declare_par", nullable = false, updatable = false)
    private String declarePar;

    @Column(name = "declare_le", nullable = false, updatable = false)
    private Instant declareLe;

    private LocalDateTime fin;

    @Column(name = "retire_par")
    private String retirePar;

    @Column(name = "retire_le")
    private Instant retireLe;

    @Column(name = "chirurgien_code", updatable = false)
    private String chirurgienCode;

    @Column(name = "type_chirurgie_code", updatable = false)
    private String typeChirurgieCode;

    protected ExpositionJpa() {
    }

    public ExpositionJpa(Exposition exposition) {
        Exposition.Declaration declaration = exposition.declaration();
        this.id = exposition.id().valeur();
        this.locataireId = exposition.locataire().valeur();
        this.patientId = declaration.patient().valeur();
        this.typeId = declaration.type().valeur();
        this.installationId = declaration.installation().valeur();
        this.debut = declaration.debut();
        this.provenance = declaration.origine().provenance().name();
        this.declarePar = declaration.origine().signature().auteur().sujet();
        this.declareLe = declaration.origine().signature().le();
        this.chirurgienCode = exposition.precisions().chirurgien().map(PrecisionsIntervention.Chirurgien::code).orElse(null);
        this.typeChirurgieCode = exposition.precisions().typeChirurgie().orElse(null);
        appliquer(exposition);
    }

    /** Recopie le retrait, seule partie modifiable. */
    public final void appliquer(Exposition exposition) {
        exposition.retrait().ifPresent(retrait -> {
            this.fin = retrait.fin();
            this.retirePar = retrait.signature().auteur().sujet();
            this.retireLe = retrait.signature().le();
        });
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

    public UUID typeId() {
        return typeId;
    }

    public UUID installationId() {
        return installationId;
    }

    public LocalDateTime debut() {
        return debut;
    }

    public String provenance() {
        return provenance;
    }

    public String declarePar() {
        return declarePar;
    }

    public Instant declareLe() {
        return declareLe;
    }

    public LocalDateTime fin() {
        return fin;
    }

    public String retirePar() {
        return retirePar;
    }

    public String chirurgienCode() {
        return chirurgienCode;
    }

    public String typeChirurgieCode() {
        return typeChirurgieCode;
    }

    public Instant retireLe() {
        return retireLe;
    }
}
