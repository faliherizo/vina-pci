package ca.vinaitsolution.pci.evenement.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.evenement.infrastructure.persistance.jpa.AlertesComplicationJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AlertesComplicationDepot extends JpaRepository<AlertesComplicationJpa, UUID> {
}
