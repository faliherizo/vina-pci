package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.DefinitionJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes dérivées toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface DefinitionDepot extends JpaRepository<DefinitionJpa, UUID> {

    Optional<DefinitionJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    List<DefinitionJpa> findFirst200ByLocataireIdOrderByCode(UUID locataireId);

    List<DefinitionJpa> findFirst200ByLocataireIdAndEstPublieeTrueOrderByCode(UUID locataireId);
}
