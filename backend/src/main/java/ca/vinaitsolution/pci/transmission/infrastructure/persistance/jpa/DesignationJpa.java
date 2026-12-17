package ca.vinaitsolution.pci.transmission.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Déclencheur désigné : état (ou null), programmes en JSON, renvoi des portages (ST-28), déclarations manuelles (ST-76). */
@Entity
@Table(schema = "transmission", name = "designation")
public class DesignationJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(name = "etat_declencheur")
    private UUID etatDeclencheur;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String programmes;

    @Column(name = "portages_admission", nullable = false)
    private boolean portagesAdmission;

    @Column(name = "declarations_manuelles", nullable = false)
    private boolean declarationsManuelles;

    protected DesignationJpa() {
    }

    public DesignationJpa(UUID locataireId, UUID etatDeclencheur, String programmes, Modes modes) {
        this.locataireId = locataireId;
        this.etatDeclencheur = etatDeclencheur;
        this.programmes = programmes;
        this.portagesAdmission = modes.portagesAdmission();
        this.declarationsManuelles = modes.declarationsManuelles();
    }

    /** Renvoi des portages au système d'admission (ST-28), déclarations SI-SPIN saisies à la main (ST-76). */
    public record Modes(boolean portagesAdmission, boolean declarationsManuelles) {
    }

    public boolean declarationsManuelles() {
        return declarationsManuelles;
    }

    public boolean portagesAdmission() {
        return portagesAdmission;
    }

    public UUID etatDeclencheur() {
        return etatDeclencheur;
    }

    public String programmes() {
        return programmes;
    }
}
