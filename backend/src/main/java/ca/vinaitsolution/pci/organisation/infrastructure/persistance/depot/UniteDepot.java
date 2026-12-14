package ca.vinaitsolution.pci.organisation.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.InstallationJpa;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.UniteJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Unités d'une installation du tenant ; la portée du tenant est appliquée par l'adaptateur appelant. */
public interface UniteDepot extends JpaRepository<UniteJpa, InstallationJpa.Cle> {

    List<UniteJpa> findByLocataireIdAndInstallationIdOrderByCodeAsc(UUID locataireId, UUID installationId, Limit limite);

    Optional<UniteJpa> findByLocataireIdAndInstallationIdAndId(UUID locataireId, UUID installationId, UUID id);
}
