package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.CasCandidatJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes dérivées toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface CasCandidatDepot extends JpaRepository<CasCandidatJpa, UUID> {

    boolean existsByLocataireIdAndDefinitionIdAndResultatId(UUID locataireId, UUID definitionId, UUID resultatId);

    Page<CasCandidatJpa> findByLocataireIdOrderByDetecteLeDescIdAsc(UUID locataireId, Pageable pagination);

    Page<CasCandidatJpa> findByLocataireIdAndInstallationIdInOrderByDetecteLeDescIdAsc(UUID locataireId,
                                                                                      Collection<UUID> installations,
                                                                                      Pageable pagination);
}
