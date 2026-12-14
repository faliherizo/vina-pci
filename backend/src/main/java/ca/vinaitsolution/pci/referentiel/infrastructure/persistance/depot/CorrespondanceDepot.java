package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CorrespondanceJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.UUID;

/** Correspondances de codes du tenant ; la portée du tenant est appliquée par l'adaptateur appelant. */
public interface CorrespondanceDepot extends JpaRepository<CorrespondanceJpa, CatalogueJpa.Cle> {

    String LIGNE = "SELECT new ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot.CorrespondanceDepot$Ligne(c, v.code) "
            + "FROM CorrespondanceJpa c, ValeurCatalogueJpa v WHERE c.locataireId = :locataire AND c.catalogueId = :catalogue "
            + "AND v.locataireId = c.locataireId AND v.id = c.valeurCatalogueId ";
    String ORDRE = "ORDER BY c.systemeSource, c.codeSource, c.effetDu DESC";
    String NOMBRE = "SELECT count(c) FROM CorrespondanceJpa c WHERE c.locataireId = :locataire AND c.catalogueId = :catalogue ";
    String EN_VIGUEUR = "AND c.effetDu <= :date AND (c.effetAu IS NULL OR :date < c.effetAu) ";

    /** Tout l'historique du catalogue, chaque correspondance avec le code de sa valeur cible. */
    @Query(value = LIGNE + ORDRE, countQuery = NOMBRE)
    Page<Ligne> correspondances(@Param("locataire") UUID locataire, @Param("catalogue") UUID catalogue, Pageable page);

    /** Les correspondances dont la période d'effet contient la date (fin exclue). */
    @Query(value = LIGNE + EN_VIGUEUR + ORDRE, countQuery = NOMBRE + EN_VIGUEUR)
    Page<Ligne> enVigueurLe(@Param("locataire") UUID locataire, @Param("catalogue") UUID catalogue, @Param("date") LocalDate date,
                            Pageable page);

    /** Ne ferme qu'une correspondance encore ouverte : 0 ligne signifie qu'un autre administrateur l'a déjà remplacée. */
    @Modifying
    @Query("UPDATE CorrespondanceJpa c SET c.effetAu = :effetAu "
            + "WHERE c.locataireId = :locataire AND c.id = :id AND c.effetAu IS NULL")
    int fermer(@Param("locataire") UUID locataire, @Param("id") UUID id, @Param("effetAu") LocalDate effetAu);

    /** Correspondance et code de sa valeur cible. */
    record Ligne(CorrespondanceJpa correspondance, String codeValeur) {
    }
}
