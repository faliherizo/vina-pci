package ca.vinaitsolution.pci.retention.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.retention.application.vue.DocumentArchiveVue;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.jpa.DocumentArchiveJpa;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA (ADR 0009), lecture seule : liste sans contenu, du plus récent au plus ancien, puis par identifiant (ordre propre
 * à chaque moteur mais stable, les documents d'un même lot partageant leur moment d'archivage).
 */
public interface DocumentArchiveDepot extends Repository<DocumentArchiveJpa, DocumentArchiveJpa.Cle> {

    String VUE = "SELECT new ca.vinaitsolution.pci.retention.application.vue.DocumentArchiveVue(d.id, d.famille, d.categorie, "
            + "d.sourceId, d.referenceLe, d.archiveLe) FROM DocumentArchiveJpa d WHERE d.locataireId = :locataire";
    String CATEGORIE = " AND (:categorie IS NULL OR d.categorie = :categorie)";

    @Query(VUE + CATEGORIE + " ORDER BY d.archiveLe DESC, d.id")
    List<DocumentArchiveVue> page(@Param("locataire") UUID locataire, @Param("categorie") String categorie, Pageable page);

    @Query("SELECT count(d) FROM DocumentArchiveJpa d WHERE d.locataireId = :locataire" + CATEGORIE)
    long denombrer(@Param("locataire") UUID locataire, @Param("categorie") String categorie);

    Optional<DocumentArchiveJpa> findByLocataireIdAndId(UUID locataireId, UUID id);
}
