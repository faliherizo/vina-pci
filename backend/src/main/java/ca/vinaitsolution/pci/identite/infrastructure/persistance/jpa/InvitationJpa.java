package ca.vinaitsolution.pci.identite.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.identite.domaine.entite.InvitationRattachement;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.util.UUID;

/** Entité JPA de {@code identite.invitation} : une au plus par compte (ADR 0036). */
@Entity
@Table(schema = "identite", name = "invitation")
public class InvitationJpa {

    @Id
    private String empreinte;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;
    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;
    @Column(name = "utilisateur_id", nullable = false, updatable = false)
    private UUID utilisateurId;
    @Column(name = "expire_le", nullable = false, updatable = false)
    private Instant expireLe;

    protected InvitationJpa() {
    }

    public InvitationJpa(InvitationRattachement invitation) {
        this.empreinte = invitation.empreinte();
        this.locataireId = invitation.locataire().valeur();
        this.utilisateurId = invitation.utilisateur().valeur();
        this.expireLe = invitation.expireLe();
    }

    public String empreinte() {
        return empreinte;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID utilisateurId() {
        return utilisateurId;
    }

    public Instant expireLe() {
        return expireLe;
    }
}
