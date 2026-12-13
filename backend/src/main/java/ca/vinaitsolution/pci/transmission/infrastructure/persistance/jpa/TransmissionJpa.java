package ca.vinaitsolution.pci.transmission.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Transmission de la boîte d'envoi : clé (tenant, identifiant), charge en JSON. */
@Entity
@Table(schema = "transmission", name = "transmission")
@IdClass(TransmissionJpa.Cle.class)
public class TransmissionJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false)
    private String destination;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String charge;

    @Column(name = "preparee_le", nullable = false)
    private Instant prepareeLe;

    @Embedded
    private Suivi suivi;

    /** Clé composée. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    /** Destination, charge JSON et moment de la préparation. */
    public record Contenu(String destination, String charge, Instant prepareeLe) {
    }

    /** Statut, tentatives, prochain essai, motif, moment de la transmission ou de la saisie, sujet de qui l'a saisie (ST-76). */
    @Embeddable
    public record Suivi(@Column(nullable = false) String statut, @Column(nullable = false) int tentatives,
                        @Column(name = "prochain_essai", nullable = false) Instant prochainEssai, String motif,
                        @Column(name = "transmise_le") Instant transmiseLe, @Column(name = "saisie_par") String saisiePar) {
    }

    protected TransmissionJpa() {
    }

    public TransmissionJpa(Cle cle, Contenu contenu, Suivi suivi) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.destination = contenu.destination();
        this.charge = contenu.charge();
        this.prepareeLe = contenu.prepareeLe();
        this.suivi = suivi;
    }

    public Cle cle() {
        return new Cle(locataireId, id);
    }

    public Contenu contenu() {
        return new Contenu(destination, charge, prepareeLe);
    }

    public Suivi suivi() {
        return suivi;
    }
}
