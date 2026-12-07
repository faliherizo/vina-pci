package ca.vinaitsolution.pci.integration.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Rapport d'une reprise du système maison (ST-47) : clé (tenant, identifiant), ajout seul. */
@Entity
@Table(schema = "integration", name = "reprise")
@IdClass(RepriseJpa.Cle.class)
public class RepriseJpa {

    /** Séparateur des codes d'agent consignés ; un code ne contient aucun caractère de contrôle (ST-52). */
    static final String SEPARATEUR_AGENTS = "\n";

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
    @Column(updatable = false)
    private LocalDate depuis;
    @Column(updatable = false, length = 5100)
    private String agents;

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
        this.depuis = chargement.portee().depuis();
        this.agents = String.join(SEPARATEUR_AGENTS, chargement.portee().agents());
    }

    /** Portée consignée ; une reprise antérieure à ST-52 n'a ni date ni agents. */
    public Portee portee() {
        List<String> codes = agents == null || agents.isEmpty() ? List.of() : List.of(agents.split(SEPARATEUR_AGENTS));
        return new Portee(depuis, codes);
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

    /** Moment du chargement, sujet du pilote et portée qu'il a choisie (ST-52). */
    public record Chargement(Instant le, String par, Portee portee) {
    }

    /** Portée du rapport : date « depuis » (nulle avant ST-52) et codes d'agent retenus. */
    public record Portee(LocalDate depuis, List<String> agents) {
    }

    /** Volumes du rapport. */
    public record Volumes(int reprises, int horsProfondeur, int doublons, int rejetees) {
    }
}
