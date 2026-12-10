package ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.BilletJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.enregistrement.ComptePrioriteEnregistrement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA (ADR 0009). Côté tenant, les requêtes sont filtrées par tenant (la RLS reste le second rideau) ; côté plateforme
 * (ADR 0060), elles portent sur tous les tenants. Un filtre facultatif vaut la chaîne vide quand il est absent.
 */
public interface BilletDepot extends JpaRepository<BilletJpa, UUID> {

    String OUVERT = "b.statut NOT IN ('RESOLU', 'FERME')";
    String FILTRES = " WHERE (:priorite = '' OR b.priorite = :priorite) AND (:statut = '' OR b.statut = :statut)"
            + " AND (:ouverts = false OR " + OUVERT + ")";

    Optional<BilletJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    Page<BilletJpa> findByLocataireIdAndDemandeurOrderByCreeLeDescIdAsc(UUID locataireId, String demandeur, Pageable pagination);

    Optional<BilletJpa> findByLocataireIdAndIdAndDemandeur(UUID locataireId, UUID id, String demandeur);

    /** File de l'éditeur : échéance de l'étape en cours d'abord, la plus proche en tête. */
    @Query(value = "SELECT b FROM BilletJpa b" + FILTRES
            + " ORDER BY CASE WHEN b.prisEnChargeLe IS NULL THEN b.echeancePriseEnCharge ELSE b.echeanceResolution END, b.id",
            countQuery = "SELECT COUNT(b) FROM BilletJpa b" + FILTRES)
    Page<BilletJpa> file(@Param("priorite") String priorite, @Param("statut") String statut, @Param("ouverts") boolean ouverts,
                         Pageable pagination);

    @Query("SELECT new ca.vinaitsolution.pci.soutien.infrastructure.persistance.enregistrement.ComptePrioriteEnregistrement(b.priorite, COUNT(b))"
            + " FROM BilletJpa b WHERE " + OUVERT + " GROUP BY b.priorite")
    List<ComptePrioriteEnregistrement> ouvertsParPriorite();

    /** Retard au sens de l'annexe 5, même règle que {@code PolitiqueRetardBillet} : prise en charge ou résolution échue. */
    @Query("SELECT COUNT(b) FROM BilletJpa b WHERE (b.prisEnChargeLe IS NULL AND b.echeancePriseEnCharge < :maintenant)"
            + " OR (" + OUVERT + " AND b.echeanceResolution < :maintenant)")
    long enRetard(@Param("maintenant") Instant maintenant);
}
