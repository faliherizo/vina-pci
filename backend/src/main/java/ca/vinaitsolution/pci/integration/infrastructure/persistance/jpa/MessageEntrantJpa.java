package ca.vinaitsolution.pci.integration.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.integration.domaine.entite.MessageEntrant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.util.UUID;

/** Entité JPA de {@code integration.message} : en-tête et issue, jamais le contenu (ENF-021). */
@Entity
@Table(schema = "integration", name = "message")
public class MessageEntrantJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "connecteur_id", nullable = false, updatable = false)
    private UUID connecteurId;

    @Column(nullable = false, updatable = false)
    private String controle;

    @Column(nullable = false)
    private String evenement;

    @Column(nullable = false)
    private String statut;

    private String motif;

    @Column(name = "recu_le", nullable = false)
    private Instant recuLe;

    protected MessageEntrantJpa() {
    }

    public MessageEntrantJpa(MessageEntrant message) {
        this.id = message.id().valeur();
        this.locataireId = message.locataire().valeur();
        this.connecteurId = message.connecteur().valeur();
        this.controle = message.reception().controle();
        this.evenement = message.reception().evenement();
        this.statut = message.reception().statut().name();
        this.motif = message.reception().motif().orElse(null);
        this.recuLe = message.reception().recuLe();
    }

    public UUID id() {
        return id;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID connecteurId() {
        return connecteurId;
    }

    public String controle() {
        return controle;
    }

    public String evenement() {
        return evenement;
    }

    public String statut() {
        return statut;
    }

    public String motif() {
        return motif;
    }

    public Instant recuLe() {
        return recuLe;
    }
}
