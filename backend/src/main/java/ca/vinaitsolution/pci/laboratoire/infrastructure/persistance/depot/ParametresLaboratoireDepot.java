package ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.jpa.ParametresLaboratoireJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Clé = tenant : {@code findById} ne lit que la ligne du tenant demandé ; la RLS reste le second rideau. */
public interface ParametresLaboratoireDepot extends JpaRepository<ParametresLaboratoireJpa, UUID> {
}
