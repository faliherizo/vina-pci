package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Catalogues du tenant ; la portée du tenant est appliquée par l'adaptateur appelant. */
public interface CatalogueDepot extends JpaRepository<CatalogueJpa, CatalogueJpa.Cle> {

    List<CatalogueJpa> findByLocataireIdOrderByCodeAsc(UUID locataireId, Limit limite);
}
