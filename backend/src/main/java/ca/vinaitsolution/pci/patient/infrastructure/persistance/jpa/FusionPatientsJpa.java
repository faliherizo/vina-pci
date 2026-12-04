package ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Fusion de dossiers (ST-38, ADR 0041) : clé (tenant, identifiant) ; la défusion est renseignée une seule fois. */
@Entity
@Table(schema = "patient", name = "fusion")
@IdClass(FusionPatientsJpa.Cle.class)
public class FusionPatientsJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(name = "survivant_id", nullable = false, updatable = false)
    private UUID survivantId;

    @Column(name = "absorbe_id", nullable = false, updatable = false)
    private UUID absorbeId;

    @Column(nullable = false, updatable = false)
    private String origine;

    @Column(name = "appliquee_le", nullable = false, updatable = false)
    private Instant appliqueeLe;

    @Column(name = "defaite_par")
    private String defaitePar;

    @Column(name = "defaite_le")
    private Instant defaiteLe;

    @Column(name = "motif_defusion")
    private String motifDefusion;

    /** Clé composée. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    /** Dossiers en cause. */
    public record Parties(UUID survivant, UUID absorbe) {
    }

    /** Application : provenance et moment. */
    public record Application(String origine, Instant le) {
    }

    /** Défusion : qui, quand, pourquoi. */
    public record Defusion(String par, Instant le, String motif) {
    }

    protected FusionPatientsJpa() {
    }

    public FusionPatientsJpa(Cle cle, Parties parties, Application application) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.survivantId = parties.survivant();
        this.absorbeId = parties.absorbe();
        this.origine = application.origine();
        this.appliqueeLe = application.le();
    }

    public void defaire(Defusion defusion) {
        this.defaitePar = defusion.par();
        this.defaiteLe = defusion.le();
        this.motifDefusion = defusion.motif();
    }

    public Cle cle() {
        return new Cle(locataireId, id);
    }

    public Parties parties() {
        return new Parties(survivantId, absorbeId);
    }

    public Application application() {
        return new Application(origine, appliqueeLe);
    }

    /** Défusion si elle a eu lieu, sinon {@code null} (lu par le mappeur seulement). */
    public Defusion defusion() {
        return defaiteLe == null ? null : new Defusion(defaitePar, defaiteLe, motifDefusion);
    }
}
