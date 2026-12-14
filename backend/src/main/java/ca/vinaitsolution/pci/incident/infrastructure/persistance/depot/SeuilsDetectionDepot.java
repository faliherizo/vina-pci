package ca.vinaitsolution.pci.incident.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.incident.infrastructure.persistance.jpa.SeuilsDetectionJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Clé = tenant ; la RLS reste le second rideau. L'écriture, une insertion à clause de conflit, est faite par l'adaptateur. */
public interface SeuilsDetectionDepot extends JpaRepository<SeuilsDetectionJpa, UUID> {
}
