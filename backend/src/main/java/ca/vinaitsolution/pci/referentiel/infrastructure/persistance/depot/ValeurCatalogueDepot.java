package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.ValeurCatalogueJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Valeurs des catalogues du tenant ; la portée du tenant est appliquée par l'adaptateur appelant. */
public interface ValeurCatalogueDepot extends JpaRepository<ValeurCatalogueJpa, CatalogueJpa.Cle> {

    /** Tout l'historique du catalogue. */
    Page<ValeurCatalogueJpa> findByLocataireIdAndCatalogueId(UUID locataireId, UUID catalogueId, Pageable page);

    /** Les valeurs dont la période d'effet contient la date (fin exclue). */
    @Query("SELECT v FROM ValeurCatalogueJpa v WHERE v.locataireId = :locataire AND v.catalogueId = :catalogue "
            + "AND v.effetDu <= :date AND (v.effetAu IS NULL OR :date < v.effetAu)")
    Page<ValeurCatalogueJpa> enVigueurLe(@Param("locataire") UUID locataire, @Param("catalogue") UUID catalogue,
                                         @Param("date") LocalDate date, Pageable page);

    List<ValeurCatalogueJpa> findByLocataireIdAndCatalogueIdOrderByOrdreAscCodeAsc(UUID locataireId, UUID catalogueId, Limit limite);

    /** Valeur ciblée, au jour donné, par la correspondance de l'origine dans le catalogue de ce code (MT-04, règle 7). */
    @Query("SELECT v FROM ValeurCatalogueJpa v, CorrespondanceJpa c, CatalogueJpa k "
            + "WHERE c.locataireId = :#{#resolution.locataire()} AND k.code = :#{#resolution.catalogue()} "
            + "AND c.systemeSource = :#{#resolution.systeme()} AND c.codeSource = :#{#resolution.code()} "
            + "AND c.effetDu <= :#{#resolution.jour()} AND (c.effetAu IS NULL OR :#{#resolution.jour()} < c.effetAu) "
            + "AND k.locataireId = c.locataireId AND k.id = c.catalogueId "
            + "AND v.locataireId = c.locataireId AND v.id = c.valeurCatalogueId")
    Optional<ValeurCatalogueJpa> resoudre(@Param("resolution") Resolution resolution);

    /** Critères d'une résolution de code source. */
    record Resolution(UUID locataire, String catalogue, String systeme, String code, LocalDate jour) {
    }
}
