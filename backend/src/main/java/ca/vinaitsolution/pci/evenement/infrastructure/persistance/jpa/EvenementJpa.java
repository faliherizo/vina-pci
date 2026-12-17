package ca.vinaitsolution.pci.evenement.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/** Événement de la fiche patient : écrit une fois (ajout seul). */
@Entity
@Table(schema = "evenement", name = "evenement")
public class EvenementJpa {

    /** Valeurs (JSON) et déclaration : qui, quand. */
    public record Saisie(String valeurs, String declarePar, Instant declareLe) {
    }

    /** Patient, formulaire et version, installation, moment. */
    public record Contexte(UUID patientId, UUID formulaireId, int version, UUID installationId, LocalDateTime moment) {
    }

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

    @Column(name = "formulaire_id", nullable = false, updatable = false)
    private UUID formulaireId;

    @Column(name = "formulaire_version", nullable = false, updatable = false)
    private int version;

    @Column(name = "installation_id", nullable = false, updatable = false)
    private UUID installationId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime moment;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, updatable = false)
    private String valeurs;

    @Column(name = "declare_par", nullable = false, updatable = false)
    private String declarePar;

    @Column(name = "declare_le", nullable = false, updatable = false)
    private Instant declareLe;

    protected EvenementJpa() {
    }

    public EvenementJpa(UUID id, UUID locataireId, Contexte contexte, Saisie saisie) {
        this.id = id;
        this.locataireId = locataireId;
        this.patientId = contexte.patientId();
        this.formulaireId = contexte.formulaireId();
        this.version = contexte.version();
        this.installationId = contexte.installationId();
        this.moment = contexte.moment();
        this.valeurs = saisie.valeurs();
        this.declarePar = saisie.declarePar();
        this.declareLe = saisie.declareLe();
    }

    public UUID id() {
        return id;
    }

    public Contexte contexte() {
        return new Contexte(patientId, formulaireId, version, installationId, moment);
    }

    public String valeurs() {
        return valeurs;
    }

    public String declarePar() {
        return declarePar;
    }

    public Instant declareLe() {
        return declareLe;
    }
}
