package ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Compte ODBC du tenant (ST-74), en lecture seule : la base l'écrit par ses fonctions de gestion, l'API ne fait que le lister. */
@Entity
@Immutable
@Table(schema = "rapports_interne", name = "compte_odbc")
@IdClass(CompteOdbcJpa.Cle.class)
public class CompteOdbcJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    @Column(name = "nom_role")
    private String nomRole;

    @Column(nullable = false)
    private String libelle;

    @Column(name = "cree_par", nullable = false)
    private String creePar;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    @Column(name = "renouvele_le")
    private Instant renouveleLe;

    @Column(name = "revoque_le")
    private Instant revoqueLe;

    protected CompteOdbcJpa() {
        // Requis par JPA.
    }

    public String nomRole() {
        return nomRole;
    }

    public String libelle() {
        return libelle;
    }

    public String creePar() {
        return creePar;
    }

    public Instant creeLe() {
        return creeLe;
    }

    public Instant renouveleLe() {
        return renouveleLe;
    }

    public record Cle(UUID locataireId, String nomRole) implements Serializable {
    }
}
