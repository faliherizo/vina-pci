package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.ParametresSurveillanceJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Clé = tenant : {@code findById} ne lit que la ligne du tenant demandé ; la RLS reste le second rideau. */
public interface ParametresSurveillanceDepot extends JpaRepository<ParametresSurveillanceJpa, UUID> {
}
