package ca.vinaitsolution.pci.exposition.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.exposition.infrastructure.persistance.jpa.ExpositionJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface ExpositionDepot extends JpaRepository<ExpositionJpa, UUID> {

    Optional<ExpositionJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    boolean existsByLocataireIdAndPatientIdAndTypeIdAndDebut(UUID locataireId, UUID patientId, UUID typeId, LocalDateTime debut);

    Page<ExpositionJpa> findByLocataireIdAndPatientIdInOrderByDebutDescIdAsc(UUID locataireId, Collection<UUID> patientIds,
                                                                         Pageable pagination);

    List<ExpositionJpa> findByLocataireIdAndPatientIdAndDebutLessThanEqualOrderByDebutDescIdAsc(UUID locataireId, UUID patientId,
                                                                                                LocalDateTime moment,
                                                                                                Pageable pagination);

    /**
     * Cumuls par type (règle 4) : [type, jours-exposition, expositions commencées]. Jour de début compté, jour de fin non compté,
     * {@code apres} = lendemain du dernier jour de la période. Même convention que {@code Periode#joursCouverts}.
     */
    @Query(value = "SELECT e.type_id, COALESCE(SUM(GREATEST(0, LEAST(COALESCE(CAST(e.fin AS date), :apres), :apres) "
            + "- GREATEST(CAST(e.debut AS date), :debut))), 0), "
            + "COUNT(*) FILTER (WHERE CAST(e.debut AS date) >= :debut) FROM exposition.exposition e "
            + "WHERE e.locataire_id = :locataire AND e.installation_id = :installation AND CAST(e.debut AS date) < :apres "
            + "AND (e.fin IS NULL OR CAST(e.fin AS date) >= :debut) GROUP BY e.type_id ORDER BY e.type_id", nativeQuery = true)
    List<Object[]> cumuls(@Param("locataire") UUID locataire, @Param("installation") UUID installation,
                          @Param("debut") LocalDate debut, @Param("apres") LocalDate apres);

    /** ST-21 : interventions candidates à l'attribution des cas (type, patients, commencées depuis {@code debut}). */
    @Query(value = "SELECT * FROM exposition.exposition e WHERE e.locataire_id = :locataire AND e.type_id = :type "
            + "AND e.patient_id IN (:patients) AND CAST(e.debut AS date) >= :debut", nativeQuery = true)
    List<ExpositionJpa> candidates(@Param("locataire") UUID locataire, @Param("type") UUID type, @Param("patients") Collection<UUID> patients,
                                   @Param("debut") LocalDate debut);
}
