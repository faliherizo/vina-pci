package ca.vinaitsolution.pci.notification.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.ParametresNotificationJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Paramètres des notifications par tenant (ST-32). */
public interface ParametresNotificationDepot extends JpaRepository<ParametresNotificationJpa, UUID> {
}
