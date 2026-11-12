package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Ligne de {@code eclosion.rattachement} : en ajout seul (EF-018). */
@Embeddable
public class RattachementJpa {

    @Column(name = "locataire_id", nullable = false)
    private UUID locataireId;

    @Column(name = "cas_id", nullable = false)
    private UUID casId;

    @Column(nullable = false, length = 500)
    private String justification;

    @Column(name = "rattache_par", nullable = false)
    private String rattachePar;

    @Column(name = "rattache_le", nullable = false)
    private Instant rattacheLe;

    protected RattachementJpa() {
    }

    /** Cas rattaché et trace du rattachement. */
    public record Colonnes(UUID casId, String justification, String rattachePar, Instant rattacheLe) {
    }

    public RattachementJpa(UUID locataireId, Colonnes colonnes) {
        this.locataireId = locataireId;
        this.casId = colonnes.casId();
        this.justification = colonnes.justification();
        this.rattachePar = colonnes.rattachePar();
        this.rattacheLe = colonnes.rattacheLe();
    }

    public Colonnes colonnes() {
        return new Colonnes(casId, justification, rattachePar, rattacheLe);
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof RattachementJpa rattachement && locataireId.equals(rattachement.locataireId)
                && casId.equals(rattachement.casId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(locataireId, casId);
    }
}
