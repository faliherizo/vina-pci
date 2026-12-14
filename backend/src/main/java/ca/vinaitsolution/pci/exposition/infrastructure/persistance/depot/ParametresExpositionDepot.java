package ca.vinaitsolution.pci.exposition.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.exposition.infrastructure.persistance.jpa.ParametresExpositionJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Une ligne par tenant (clé = tenant) ; la RLS filtre en second rideau. */
public interface ParametresExpositionDepot extends JpaRepository<ParametresExpositionJpa, UUID> {
}
