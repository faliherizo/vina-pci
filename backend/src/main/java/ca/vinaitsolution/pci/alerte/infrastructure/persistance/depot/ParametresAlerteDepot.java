package ca.vinaitsolution.pci.alerte.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.ParametresAlerteJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Clé = tenant : {@code findById} ne lit que la ligne du tenant demandé ; la RLS reste le second rideau. */
public interface ParametresAlerteDepot extends JpaRepository<ParametresAlerteJpa, UUID> {
}
