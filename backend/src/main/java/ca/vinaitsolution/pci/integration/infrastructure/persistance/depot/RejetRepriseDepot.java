package ca.vinaitsolution.pci.integration.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.integration.infrastructure.persistance.jpa.RejetRepriseJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Lignes rejetées des reprises ; la RLS reste le second rideau. */
public interface RejetRepriseDepot extends JpaRepository<RejetRepriseJpa, RejetRepriseJpa.Cle> {

    Page<RejetRepriseJpa> findByLocataireIdAndRepriseIdOrderByLigneAsc(UUID locataireId, UUID repriseId, Pageable page);
}
