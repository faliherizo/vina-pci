package ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.LocalDateTime;
import java.util.UUID;

/** Entité JPA de {@code precaution.precaution} (ADR 0009) ; fin et motif de levée présents ensemble ou absents ensemble. */
@Entity
@Table(schema = "precaution", name = "precaution")
public class PrecautionJpa {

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

    @Column(name = "type_id", nullable = false, updatable = false)
    private UUID typeId;

    @Column(name = "motif_id", nullable = false, updatable = false)
    private UUID motifId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime debut;

    @Column
    private LocalDateTime fin;

    @Column(name = "motif_levee_id")
    private UUID motifLeveeId;

    protected PrecautionJpa() {
    }

    public PrecautionJpa(Precaution precaution) {
        this.id = precaution.id().valeur();
        this.locataireId = precaution.locataire().valeur();
        this.patientId = precaution.declaration().patient().valeur();
        this.installationId = precaution.declaration().installation().valeur();
        this.typeId = precaution.declaration().motivation().type().valeur();
        this.motifId = precaution.declaration().motivation().motif().valeur();
        this.debut = precaution.declaration().debut();
        this.fin = precaution.levee().map(Levee::fin).orElse(null);
        this.motifLeveeId = precaution.levee().map(levee -> levee.motif().valeur()).orElse(null);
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

    public UUID installationId() {
        return installationId;
    }

    public UUID typeId() {
        return typeId;
    }

    public UUID motifId() {
        return motifId;
    }

    public LocalDateTime debut() {
        return debut;
    }

    public LocalDateTime fin() {
        return fin;
    }

    public UUID motifLeveeId() {
        return motifLeveeId;
    }
}
