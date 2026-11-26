package ca.vinaitsolution.pci.identite.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.identite.infrastructure.persistance.jpa.ParametresSessionJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ParametresSessionDepot extends JpaRepository<ParametresSessionJpa, UUID> {
}
