package ca.vinaitsolution.pci.configuration.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.configuration.infrastructure.persistance.jpa.TableauDeBordJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Clé = tenant ; la RLS reste le second rideau. */
public interface TableauDeBordDepot extends JpaRepository<TableauDeBordJpa, UUID> {
}
