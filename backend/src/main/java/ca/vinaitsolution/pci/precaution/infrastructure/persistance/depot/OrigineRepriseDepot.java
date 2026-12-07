package ca.vinaitsolution.pci.precaution.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.OrigineRepriseJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : origines des précautions reprises (ST-54), toujours filtrées par tenant. */
public interface OrigineRepriseDepot extends JpaRepository<OrigineRepriseJpa, UUID> {

    List<OrigineRepriseJpa> findByLocataireIdAndIdIn(UUID locataireId, Collection<UUID> ids);
}
