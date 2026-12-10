package ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.MessageBilletJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : fil d'un billet, dans l'ordre d'envoi. */
public interface MessageBilletDepot extends JpaRepository<MessageBilletJpa, UUID> {

    List<MessageBilletJpa> findByLocataireIdAndBilletIdOrderByEnvoyeLeAscIdAsc(UUID locataireId, UUID billetId);
}
