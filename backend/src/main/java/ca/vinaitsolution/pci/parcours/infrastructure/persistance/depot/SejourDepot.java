package ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.SejourJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes dérivées toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface SejourDepot extends JpaRepository<SejourJpa, UUID> {

    Optional<SejourJpa> findByLocataireIdAndInstallationIdAndNumeroVisite(UUID locataireId, UUID installationId,
                                                                          String numeroVisite);

    Optional<SejourJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    List<SejourJpa> findFirst200ByLocataireIdAndPatientIdOrderByAdmisLeDesc(UUID locataireId, UUID patientId);
}
