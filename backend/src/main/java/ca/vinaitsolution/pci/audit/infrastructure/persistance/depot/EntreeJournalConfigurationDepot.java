package ca.vinaitsolution.pci.audit.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.audit.infrastructure.persistance.jpa.EntreeJournalConfigurationJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

/** Entrées du journal de configuration ; la portée du tenant est appliquée par l'adaptateur appelant. */
public interface EntreeJournalConfigurationDepot extends JpaRepository<EntreeJournalConfigurationJpa, EntreeJournalConfigurationJpa.Cle>,
        JpaSpecificationExecutor<EntreeJournalConfigurationJpa> {

    @Query("SELECT COALESCE(MAX(e.version), 0) FROM EntreeJournalConfigurationJpa e WHERE e.cle.locataireId = :locataire "
            + "AND e.famille = :famille AND e.objet = :objet")
    int derniereVersion(@Param("locataire") UUID locataire, @Param("famille") String famille, @Param("objet") String objet);

    Page<EntreeJournalConfigurationJpa> findByCleLocataireIdAndFamilleAndObjet(UUID locataireId, String famille, String objet,
                                                                               Pageable page);

    Optional<EntreeJournalConfigurationJpa> findByCleLocataireIdAndFamilleAndObjetAndVersion(UUID locataireId, String famille,
                                                                                              String objet, int version);

    Page<EntreeJournalConfigurationJpa> findByCleLocataireId(UUID locataireId, Pageable page);
}
