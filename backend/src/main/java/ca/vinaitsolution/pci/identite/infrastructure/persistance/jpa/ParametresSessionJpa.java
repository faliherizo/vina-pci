package ca.vinaitsolution.pci.identite.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.UUID;

/** Entité JPA de {@code identite.parametres_session} : une ligne par tenant (ADR 0009, ST-25). */
@Entity
@Table(schema = "identite", name = "parametres_session")
public class ParametresSessionJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(name = "inactivite_minutes", nullable = false)
    private int inactiviteMinutes;

    protected ParametresSessionJpa() {
    }

    public ParametresSessionJpa(UUID locataireId, int inactiviteMinutes) {
        this.locataireId = locataireId;
        this.inactiviteMinutes = inactiviteMinutes;
    }

    public int inactiviteMinutes() {
        return inactiviteMinutes;
    }
}
