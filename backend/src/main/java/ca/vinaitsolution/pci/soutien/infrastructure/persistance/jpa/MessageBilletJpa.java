package ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Message;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.util.UUID;

/** Entité JPA de {@code soutien.message_billet} : un message ne change plus une fois envoyé. */
@Entity
@Table(schema = "soutien", name = "message_billet")
public class MessageBilletJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "billet_id", nullable = false, updatable = false)
    private UUID billetId;

    @Column(nullable = false, updatable = false)
    private String auteur;

    @Column(nullable = false, updatable = false)
    private String texte;

    @Column(name = "envoye_le", nullable = false, updatable = false)
    private Instant envoyeLe;

    protected MessageBilletJpa() {
    }

    public MessageBilletJpa(LocataireId locataire, BilletId billet, Message message) {
        this.id = message.id();
        this.locataireId = locataire.valeur();
        this.billetId = billet.valeur();
        this.auteur = message.auteur().name();
        this.texte = message.texte().valeur();
        this.envoyeLe = message.envoyeLe();
    }

    public UUID id() {
        return id;
    }

    public String auteur() {
        return auteur;
    }

    public String texte() {
        return texte;
    }

    public Instant envoyeLe() {
        return envoyeLe;
    }

    @Override
    public String toString() {
        return "MessageBilletJpa[" + id + "]";
    }
}
