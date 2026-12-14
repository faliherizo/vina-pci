package ca.vinaitsolution.pci.notification.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.DestinatairesJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Clé = tenant ; la RLS reste le second rideau. */
public interface DestinatairesDepot extends JpaRepository<DestinatairesJpa, UUID> {
}
