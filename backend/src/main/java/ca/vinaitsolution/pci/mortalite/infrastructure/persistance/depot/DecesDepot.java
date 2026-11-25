package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa.DecesJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface DecesDepot extends JpaRepository<DecesJpa, UUID> {

    Optional<DecesJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    Optional<DecesJpa> findFirstByLocataireIdAndPatientIdAndRetireLeIsNull(UUID locataireId, UUID patientId);

}
