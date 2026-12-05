package ca.vinaitsolution.pci.integration.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.integration.infrastructure.persistance.jpa.RepriseJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Rapports des reprises ; la RLS reste le second rideau. */
public interface RepriseDepot extends JpaRepository<RepriseJpa, RepriseJpa.Cle> {

    Page<RepriseJpa> findByLocataireIdOrderByChargeLeDescIdAsc(UUID locataireId, Pageable page);

    boolean existsByLocataireIdAndId(UUID locataireId, UUID id);
}
