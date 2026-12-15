package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;
import ca.vinaitsolution.pci.surveillance.application.vue.CasPatientVue;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.CasJpa;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes dérivées toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface CasDepot extends JpaRepository<CasJpa, UUID>, JpaSpecificationExecutor<CasJpa> {

    boolean existsByLocataireIdAndDefinitionIdAndResultatId(UUID locataireId, UUID definitionId, UUID resultatId);

    Optional<CasJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    boolean existsByLocataireIdAndIdAndPatientId(UUID locataireId, UUID id, UUID patientId);

    /** Doublon d'une reprise (ST-49) : même patient, même programme, même début. */
    boolean existsByLocataireIdAndPatientIdAndProgrammeIdAndDebut(UUID locataireId, UUID patientId, UUID programmeId, LocalDate debut);

    /** Verrou de ligne (SELECT … FOR UPDATE) : la version est comparée sans écriture concurrente possible (CA-4). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CasJpa> findForUpdateByLocataireIdAndId(UUID locataireId, UUID id);

    List<CasJpa> findByLocataireIdAndIdIn(UUID locataireId, Collection<UUID> ids);

    /** Cas récents des programmes surveillés par un signal (ST-06) ; la pagination porte la borne. */
    List<CasJpa> findByLocataireIdAndProgrammeIdInAndDebutGreaterThanEqualOrderByDebutDescIdAsc(UUID locataireId,
                                                                                                Collection<UUID> programmes,
                                                                                                LocalDate depuis,
                                                                                                Pageable pagination);

    Page<CasJpa> findByLocataireIdOrderBySignaleLeDescIdAsc(UUID locataireId, Pageable pagination);

    Page<CasJpa> findByLocataireIdAndPatientIdInOrderBySignaleLeDescIdAsc(UUID locataireId, Collection<UUID> patientIds,
                                                                     Pageable pagination);

    Page<CasJpa> findByLocataireIdAndInstallationIdInOrderBySignaleLeDescIdAsc(UUID locataireId, Collection<UUID> installations,
                                                                               Pageable pagination);

    Page<CasJpa> findByLocataireIdAndPatientIdInAndInstallationIdInOrderBySignaleLeDescIdAsc(UUID locataireId,
                                                                                             Collection<UUID> patientIds,
                                                                                           Collection<UUID> installations,
                                                                                           Pageable pagination);

    /** Cas d'un lot de patients débutés dans la période, bornes incluses (ST-22 ; ST-70 d), par patient puis du plus récent. */
    @Query("select new ca.vinaitsolution.pci.surveillance.application.vue.CasPatientVue(c.id, c.patientId, c.programmeId, c.debut,"
            + " c.acquisition) from CasJpa c where c.locataireId = :locataire and c.patientId in :patients"
            + " and c.debut between :#{#periode.debut()} and :#{#periode.fin()} order by c.patientId, c.debut desc, c.id")
    List<CasPatientVue> casDesPatients(@Param("locataire") UUID locataire, @Param("patients") Collection<UUID> patients,
                                       @Param("periode") DiagnosticsPatients.Periode periode, Limit borne);
}
