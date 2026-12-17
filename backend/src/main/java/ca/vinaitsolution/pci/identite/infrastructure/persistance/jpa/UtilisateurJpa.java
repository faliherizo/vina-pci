package ca.vinaitsolution.pci.identite.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.identite.domaine.entite.Utilisateur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.util.UUID;

/** Entité JPA de {@code identite.utilisateur} (ADR 0009). */
@Entity
@Table(schema = "identite", name = "utilisateur")
public class UtilisateurJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(nullable = false, updatable = false)
    private String sujet;

    @Column(name = "nom_affiche", nullable = false)
    private String nomAffiche;

    @Column(name = "est_actif", nullable = false)
    private boolean estActif;

    protected UtilisateurJpa() {
    }

    /** Entité à persister (ou à fusionner) pour cet utilisateur du domaine. */
    public UtilisateurJpa(Utilisateur utilisateur) {
        this.id = utilisateur.id().valeur();
        this.locataireId = utilisateur.locataire().valeur();
        this.sujet = utilisateur.identite().sujet().valeur();
        this.nomAffiche = utilisateur.identite().nom().valeur();
        this.estActif = utilisateur.estActif();
    }

    public UUID id() {
        return id;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public String sujet() {
        return sujet;
    }

    public String nomAffiche() {
        return nomAffiche;
    }

    public boolean estActif() {
        return estActif;
    }
}
