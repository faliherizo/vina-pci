package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa.ParametresEclosionJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Une ligne par tenant (clé = tenant) ; la RLS filtre en second rideau. */
public interface ParametresEclosionDepot extends JpaRepository<ParametresEclosionJpa, UUID> {
}
