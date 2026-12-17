package ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.precaution.domaine.valeur.OriginePrecaution;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Entité JPA de {@code precaution.origine_reprise} (ST-54) : origine d'une précaution reprise, écrite une seule fois. */
@Entity
@Table(schema = "precaution", name = "origine_reprise")
public class OrigineRepriseJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(updatable = false)
    private String notes;

    @Column(name = "prelevement_le", updatable = false)
    private LocalDate prelevementLe;

    @Column(updatable = false)
    private String resultat;

    protected OrigineRepriseJpa() {
    }

    public OrigineRepriseJpa(UUID locataireId, UUID id, OriginePrecaution origine) {
        this.locataireId = locataireId;
        this.id = id;
        this.notes = origine.notes().orElse(null);
        this.prelevementLe = origine.prelevementLe().orElse(null);
        this.resultat = origine.resultat().orElse(null);
    }

    public UUID id() {
        return id;
    }

    public OriginePrecaution origine() {
        return new OriginePrecaution(Optional.ofNullable(notes), Optional.ofNullable(prelevementLe), Optional.ofNullable(resultat));
    }
}
