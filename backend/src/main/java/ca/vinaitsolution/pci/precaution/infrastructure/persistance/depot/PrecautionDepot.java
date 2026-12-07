package ca.vinaitsolution.pci.precaution.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.PrecautionJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes dérivées toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface PrecautionDepot extends JpaRepository<PrecautionJpa, UUID> {

    Optional<PrecautionJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    boolean existsByLocataireIdAndPatientIdAndTypeIdAndDebut(UUID locataireId, UUID patientId, UUID typeId, LocalDateTime debut);

    Page<PrecautionJpa> findByLocataireIdAndPatientIdInOrderByDebutDescIdAsc(UUID locataireId, Collection<UUID> patientIds,
                                                                         Pageable pagination);

    Page<PrecautionJpa> findByLocataireIdAndPatientIdInAndInstallationIdInOrderByDebutDescIdAsc(UUID locataireId,
                                                                                             Collection<UUID> patientIds,
                                                                                             Collection<UUID> installations,
                                                                                             Pageable pagination);

    /**
     * ST-51 : une précaution du patient en vigueur pendant la journée {@code [debut, apres[} — débutée avant sa fin, non levée ou levée
     * depuis son début (JPQL portable, ADR 0039).
     */
    @Query("SELECT COUNT(p) > 0 FROM PrecautionJpa p WHERE p.locataireId = :locataire AND p.patientId = :patient "
            + "AND p.debut < :apres AND (p.fin IS NULL OR p.fin >= :debut)")
    boolean estActivePendant(@Param("locataire") UUID locataire, @Param("patient") UUID patient, @Param("debut") LocalDateTime debut,
                             @Param("apres") LocalDateTime apres);
}
