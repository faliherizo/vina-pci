package ca.vinaitsolution.pci.evenement.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Formulaires d'alerte du tenant : tableau JSON d'identifiants (ST-23). */
@Entity
@Table(schema = "evenement", name = "alertes_complication")
public class AlertesComplicationJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "formulaires", nullable = false)
    private String formulaires;

    protected AlertesComplicationJpa() {
    }

    public AlertesComplicationJpa(UUID locataireId, String formulaires) {
        this.locataireId = locataireId;
        this.formulaires = formulaires;
    }

    public String formulaires() {
        return formulaires;
    }
}
