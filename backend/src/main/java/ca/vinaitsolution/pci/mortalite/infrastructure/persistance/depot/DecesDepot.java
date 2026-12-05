package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.depot;

import java.util.Collection;
import java.util.List;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa.DecesJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface DecesDepot extends JpaRepository<DecesJpa, UUID> {

    Optional<DecesJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    Optional<DecesJpa> findFirstByLocataireIdAndPatientIdAndRetireLeIsNull(UUID locataireId, UUID patientId);

    /** Décès actifs des dossiers donnés : au plus un par dossier (ST-22), donc borné par le nombre de dossiers réunis. */
    List<DecesJpa> findByLocataireIdAndPatientIdInAndRetireLeIsNull(UUID locataireId, Collection<UUID> patientIds);

}
