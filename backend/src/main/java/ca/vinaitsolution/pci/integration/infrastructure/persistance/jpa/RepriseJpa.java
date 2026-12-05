package ca.vinaitsolution.pci.integration.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Rapport d'une reprise du système maison (ST-47) : clé (tenant, identifiant), ajout seul. */
@Entity
@Table(schema = "integration", name = "reprise")
@IdClass(RepriseJpa.Cle.class)
public class RepriseJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String nature;

    @Column(name = "charge_le", nullable = false, updatable = false)
    private Instant chargeLe;

    @Column(name = "charge_par", nullable = false, updatable = false)
    private String chargePar;

    @Column(nullable = false, updatable = false)
    private int reprises;

    @Column(name = "hors_profondeur", nullable = false, updatable = false)
    private int horsProfondeur;

    @Column(nullable = false, updatable = false)
    private int doublons;

    @Column(nullable = false, updatable = false)
    private int rejetees;

    protected RepriseJpa() {
    }

    public RepriseJpa(Cle cle, String nature, Chargement chargement, Volumes volumes) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.nature = nature;
        this.chargeLe = chargement.le();
        this.chargePar = chargement.par();
        this.reprises = volumes.reprises();
        this.horsProfondeur = volumes.horsProfondeur();
        this.doublons = volumes.doublons();
        this.rejetees = volumes.rejetees();
    }

    public UUID id() {
        return id;
    }

    public String nature() {
        return nature;
    }

    public Instant chargeLe() {
        return chargeLe;
    }

    public Volumes volumes() {
        return new Volumes(reprises, horsProfondeur, doublons, rejetees);
    }

    /** Clé composée. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    /** Moment du chargement et sujet du pilote. */
    public record Chargement(Instant le, String par) {
    }

    /** Volumes du rapport. */
    public record Volumes(int reprises, int horsProfondeur, int doublons, int rejetees) {
    }
}
