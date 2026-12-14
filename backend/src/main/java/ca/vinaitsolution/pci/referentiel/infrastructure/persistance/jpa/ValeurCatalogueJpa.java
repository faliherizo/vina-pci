package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entité JPA de {@code referentiel.valeur_catalogue} (ST-70 c) : la clé étrangère composite (tenant, catalogue) interdit de
 * rattacher une valeur au catalogue d'un autre tenant ; code, catalogue et début d'effet ne changent jamais.
 */
@Entity
@Table(schema = "referentiel", name = "valeur_catalogue")
@IdClass(CatalogueJpa.Cle.class)
public class ValeurCatalogueJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(name = "catalogue_id", nullable = false, updatable = false)
    private UUID catalogueId;

    @Column(nullable = false, updatable = false)
    private String code;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String libelles;

    @Column(nullable = false)
    private int ordre;

    @Column(name = "effet_du", nullable = false, updatable = false)
    private LocalDate effetDu;

    @Column(name = "effet_au")
    private LocalDate effetAu;

    @Column(name = "est_suspendue", nullable = false)
    private boolean estSuspendue;

    /** Ce qui identifie la valeur dans son catalogue. */
    public record Identite(CatalogueJpa.Cle cle, UUID catalogueId, String code, LocalDate effetDu) {
    }

    /** Ce qui se modifie : présentation, fin d'effet, suspension. */
    public record Etat(String libelles, int ordre, LocalDate effetAu, boolean estSuspendue) {
    }

    protected ValeurCatalogueJpa() {
    }

    public ValeurCatalogueJpa(Identite identite, Etat etat) {
        this.locataireId = identite.cle().locataireId();
        this.id = identite.cle().id();
        this.catalogueId = identite.catalogueId();
        this.code = identite.code();
        this.effetDu = identite.effetDu();
        modifier(etat);
    }

    public void modifier(Etat etat) {
        this.libelles = etat.libelles();
        this.ordre = etat.ordre();
        this.effetAu = etat.effetAu();
        this.estSuspendue = etat.estSuspendue();
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID id() {
        return id;
    }

    public UUID catalogueId() {
        return catalogueId;
    }

    public String code() {
        return code;
    }

    public String libelles() {
        return libelles;
    }

    public int ordre() {
        return ordre;
    }

    public LocalDate effetDu() {
        return effetDu;
    }

    public LocalDate effetAu() {
        return effetAu;
    }

    public boolean estSuspendue() {
        return estSuspendue;
    }
}
