package ca.vinaitsolution.pci.precaution.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.PrecautionJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
