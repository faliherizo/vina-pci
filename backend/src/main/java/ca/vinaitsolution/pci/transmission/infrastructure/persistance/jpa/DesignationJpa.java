package ca.vinaitsolution.pci.transmission.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Déclencheur désigné : état (ou null), programmes en JSON, renvoi des portages au système d'admission (ST-28). */
@Entity
@Table(schema = "transmission", name = "designation")
public class DesignationJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Column(name = "etat_declencheur")
    private UUID etatDeclencheur;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String programmes;

    @Column(name = "portages_admission", nullable = false)
    private boolean portagesAdmission;

    protected DesignationJpa() {
    }

    public DesignationJpa(UUID locataireId, UUID etatDeclencheur, String programmes, boolean portagesAdmission) {
        this.locataireId = locataireId;
        this.etatDeclencheur = etatDeclencheur;
        this.programmes = programmes;
        this.portagesAdmission = portagesAdmission;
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
