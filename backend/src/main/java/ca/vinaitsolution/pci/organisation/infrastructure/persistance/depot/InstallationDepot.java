package ca.vinaitsolution.pci.organisation.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.InstallationJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Installations du tenant ; la portée du tenant est appliquée par l'adaptateur appelant. */
public interface InstallationDepot extends JpaRepository<InstallationJpa, InstallationJpa.Cle> {

    List<InstallationJpa> findByLocataireIdOrderByCodeAsc(UUID locataireId, Limit limite);
}
