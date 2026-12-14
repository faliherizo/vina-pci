package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.TypeIdentifiantJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Types d'identifiant du tenant ; la portée du tenant est appliquée par l'adaptateur appelant. */
public interface TypeIdentifiantDepot extends JpaRepository<TypeIdentifiantJpa, CatalogueJpa.Cle> {

    List<TypeIdentifiantJpa> findByLocataireIdOrderByCodeAsc(UUID locataireId, Limit limite);

    List<TypeIdentifiantJpa> findByLocataireIdAndEstActifTrueOrderByCodeAsc(UUID locataireId, Limit limite);

    Optional<TypeIdentifiantJpa> findByLocataireIdAndCode(UUID locataireId, String code);
}
