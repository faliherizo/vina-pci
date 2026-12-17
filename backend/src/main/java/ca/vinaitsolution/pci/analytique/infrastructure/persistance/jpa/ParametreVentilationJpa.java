package ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.ListIndexBase;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entité JPA de {@code analytique.parametre_ventilation} (ST-36 b) : une ligne par tenant ; ses bornes d'âge, une par ligne de
 * {@code analytique.borne_tranche_age}, ordonnées par leur rang (à partir de 1).
 */
@Entity
@Table(schema = "analytique", name = "parametre_ventilation")
public class ParametreVentilationJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @ElementCollection
    @CollectionTable(schema = "analytique", name = "borne_tranche_age", joinColumns = @JoinColumn(name = "locataire_id"))
    @OrderColumn(name = "rang")
    @ListIndexBase(1)
    @Column(name = "borne", nullable = false)
    private List<Integer> bornes = new ArrayList<>();

    protected ParametreVentilationJpa() {
    }

    public ParametreVentilationJpa(UUID locataireId, List<Integer> bornes) {
        this.locataireId = locataireId;
        redefinir(bornes);
    }

    /**
     * Une nouvelle liste plutôt qu'une modification sur place : Hibernate supprime alors toutes les lignes avant de réinsérer, au lieu
     * de mettre à jour rang par rang, ce qui heurterait l'unicité {@code (locataire_id, borne)} quand les bornes se décalent.
     */
    public final void redefinir(List<Integer> nouvelles) {
        this.bornes = new ArrayList<>(nouvelles);
    }

    public List<Integer> bornes() {
        return List.copyOf(bornes);
    }
}
