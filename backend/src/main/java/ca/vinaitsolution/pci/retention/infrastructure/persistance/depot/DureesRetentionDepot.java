package ca.vinaitsolution.pci.retention.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.retention.infrastructure.persistance.jpa.DureesRetentionJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Clé = tenant ; la RLS reste le second rideau. */
public interface DureesRetentionDepot extends JpaRepository<DureesRetentionJpa, UUID> {
}
