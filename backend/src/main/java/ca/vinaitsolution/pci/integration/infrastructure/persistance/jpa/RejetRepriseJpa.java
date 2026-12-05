package ca.vinaitsolution.pci.integration.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.UUID;

/** Ligne rejetée d'une reprise (ST-47) : numéro et code du motif, jamais une valeur du fichier ; ajout seul. */
@Entity
@Table(schema = "integration", name = "reprise_rejet")
@IdClass(RejetRepriseJpa.Cle.class)
public class RejetRepriseJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    @Column(name = "reprise_id")
    private UUID repriseId;

    @Id
    private int ligne;

    @Column(nullable = false, updatable = false)
    private String cause;

    protected RejetRepriseJpa() {
    }

    public RejetRepriseJpa(Cle cle, String cause) {
        this.locataireId = cle.locataireId();
        this.repriseId = cle.repriseId();
        this.ligne = cle.ligne();
        this.cause = cause;
    }

    public int ligne() {
        return ligne;
    }

    public String cause() {
        return cause;
    }

    /** Clé composée : tenant, reprise, numéro de ligne. */
    public record Cle(UUID locataireId, UUID repriseId, int ligne) implements Serializable {
    }
}
