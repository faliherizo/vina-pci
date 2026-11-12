package ca.vinaitsolution.pci.alerte.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.AlerteJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes dérivées toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface AlerteDepot extends JpaRepository<AlerteJpa, UUID> {

    boolean existsByLocataireIdAndPortageIdAndSejourIdAndMoment(UUID locataireId, UUID portageId, UUID sejourId,
                                                                LocalDateTime moment);

    Optional<AlerteJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    Page<AlerteJpa> findByLocataireIdOrderByEmiseLeDescIdAsc(UUID locataireId, Pageable pagination);

    Page<AlerteJpa> findByLocataireIdAndAccuseLeIsNullOrderByEmiseLeDescIdAsc(UUID locataireId, Pageable pagination);

    Page<AlerteJpa> findByLocataireIdAndInstallationIdInOrderByEmiseLeDescIdAsc(UUID locataireId, Collection<UUID> installations,
                                                                              Pageable pagination);

    Page<AlerteJpa> findByLocataireIdAndInstallationIdInAndAccuseLeIsNullOrderByEmiseLeDescIdAsc(UUID locataireId,
                                                                                                Collection<UUID> installations,
                                                                                                Pageable pagination);
}
