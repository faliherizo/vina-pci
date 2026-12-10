package ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.CaptureBilletJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : capture chiffrée d'un billet. */
public interface CaptureBilletDepot extends JpaRepository<CaptureBilletJpa, UUID> {

    Optional<CaptureBilletJpa> findByLocataireIdAndBilletId(UUID locataireId, UUID billetId);
}
