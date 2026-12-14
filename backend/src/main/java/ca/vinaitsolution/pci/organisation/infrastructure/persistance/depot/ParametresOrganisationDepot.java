package ca.vinaitsolution.pci.organisation.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.ParametresOrganisationJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Paramètres de structure, un par tenant ; la portée du tenant est appliquée par l'adaptateur appelant. */
public interface ParametresOrganisationDepot extends JpaRepository<ParametresOrganisationJpa, UUID> {
}
