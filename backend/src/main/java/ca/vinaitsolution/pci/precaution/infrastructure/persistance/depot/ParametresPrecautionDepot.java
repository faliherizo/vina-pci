package ca.vinaitsolution.pci.precaution.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.ParametresPrecautionJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Clé = tenant : {@code findById} ne lit que la ligne du tenant demandé ; la RLS reste le second rideau. */
public interface ParametresPrecautionDepot extends JpaRepository<ParametresPrecautionJpa, UUID> {
}
