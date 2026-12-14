package ca.vinaitsolution.pci.transmission.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.transmission.infrastructure.persistance.jpa.DesignationJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Clé = tenant ; la RLS reste le second rideau. */
public interface DesignationDepot extends JpaRepository<DesignationJpa, UUID> {
}
