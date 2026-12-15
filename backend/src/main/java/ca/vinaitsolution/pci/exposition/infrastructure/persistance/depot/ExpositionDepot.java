package ca.vinaitsolution.pci.exposition.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.exposition.application.vue.PeriodeInterventionsVue;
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

    /** Interventions d'un type à l'installation, commencées dans la période, bornes incluses (ST-21). */
    String INTERVENTIONS = " e.locataireId = :locataire and e.typeId = :#{#periode.typeId()} and e.installationId = :#{#periode.installationId()}"
            + " and cast(e.debut as LocalDate) >= :#{#periode.debut()} and cast(e.debut as LocalDate) <= :#{#periode.fin()}";

    Optional<ExpositionJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    boolean existsByLocataireIdAndPatientIdAndTypeIdAndDebut(UUID locataireId, UUID patientId, UUID typeId, LocalDateTime debut);

    Page<ExpositionJpa> findByLocataireIdAndPatientIdInOrderByDebutDescIdAsc(UUID locataireId, Collection<UUID> patientIds,
                                                                         Pageable pagination);

    List<ExpositionJpa> findByLocataireIdAndPatientIdAndDebutLessThanEqualOrderByDebutDescIdAsc(UUID locataireId, UUID patientId,
                                                                                                LocalDateTime moment,
                                                                                                Pageable pagination);

    /**
     * Cumuls par type (règle 4) : [type, jours-exposition, expositions commencées]. Jour de début compté, jour de fin non compté,
     * {@code apres} = lendemain du dernier jour de la période. Même convention que {@code Periode#joursCouverts}. HQL portable
     * (ST-70 d) : différence de dates en jours ({@code by day}) et comptage conditionnel par {@code case}, traduits pour chaque moteur.
     */
    @Query("select e.typeId, coalesce(sum(greatest(0, (least(coalesce(cast(e.fin as LocalDate), :apres), :apres)"
            + " - greatest(cast(e.debut as LocalDate), :debut)) by day)), 0),"
            + " sum(case when cast(e.debut as LocalDate) >= :debut then 1 else 0 end) from ExpositionJpa e"
            + " where e.locataireId = :locataire and e.installationId = :installation and cast(e.debut as LocalDate) < :apres"
            + " and (e.fin is null or cast(e.fin as LocalDate) >= :debut) group by e.typeId")
    List<Object[]> cumuls(@Param("locataire") UUID locataire, @Param("installation") UUID installation,
                          @Param("debut") LocalDate debut, @Param("apres") LocalDate apres);

    /** ST-21 : interventions candidates à l'attribution des cas (type, lot de patients, commencées depuis {@code debut}). */
    @Query("select e from ExpositionJpa e where e.locataireId = :locataire and e.typeId = :type and e.patientId in :patients"
            + " and cast(e.debut as LocalDate) >= :debut")
    List<ExpositionJpa> candidates(@Param("locataire") UUID locataire, @Param("type") UUID type, @Param("patients") Collection<UUID> patients,
                                   @Param("debut") LocalDate debut);

    /** ST-21 : interventions d'un type commencées dans la période à l'installation, par code de chirurgien ; jamais de nom (ST-37). */
    @Query("select e.chirurgienCode, count(e) from ExpositionJpa e where" + INTERVENTIONS + " and e.chirurgienCode is not null"
            + " group by e.chirurgienCode")
    List<Object[]> parChirurgien(@Param("locataire") UUID locataire, @Param("periode") PeriodeInterventionsVue periode);

    /** ST-21 : interventions d'un type commencées dans la période à l'installation, par code de type de chirurgie. */
    @Query("select e.typeChirurgieCode, count(e) from ExpositionJpa e where" + INTERVENTIONS + " and e.typeChirurgieCode is not null"
            + " group by e.typeChirurgieCode")
    List<Object[]> parTypeChirurgie(@Param("locataire") UUID locataire, @Param("periode") PeriodeInterventionsVue periode);
}
