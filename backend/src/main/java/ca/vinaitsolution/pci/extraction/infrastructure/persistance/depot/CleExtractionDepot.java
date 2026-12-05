package ca.vinaitsolution.pci.extraction.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa.CleExtractionJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

/** Clés d'extraction du tenant (ST-45) en JPQL portable (ADR 0039). */
public interface CleExtractionDepot extends JpaRepository<CleExtractionJpa, CleExtractionJpa.Cle> {

    String DU_PROPRIETAIRE = "FROM CleExtractionJpa c WHERE c.locataireId = :locataire AND c.proprietaire = :proprietaire";

    @Query(value = "SELECT c " + DU_PROPRIETAIRE + " ORDER BY c.emiseLe DESC, c.id", countQuery = "SELECT COUNT(c) " + DU_PROPRIETAIRE)
    Page<CleExtractionJpa> duProprietaire(@Param("locataire") UUID locataire, @Param("proprietaire") String proprietaire, Pageable page);

    /** Mise à jour ciblée et conditionnelle (revue ST-45, B-1) : ne réécrit jamais la révocation. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE CleExtractionJpa c SET c.derniereUtilisation = :le WHERE c.locataireId = :locataire AND c.id = :id AND c.revoqueeLe IS NULL")
    int consignerUtilisation(@Param("locataire") UUID locataire, @Param("id") UUID id, @Param("le") Instant le);

    /** La première révocation l'emporte ; une seconde ne touche aucune ligne. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE CleExtractionJpa c SET c.revoqueeLe = :le WHERE c.locataireId = :locataire AND c.id = :id AND c.revoqueeLe IS NULL")
    int revoquer(@Param("locataire") UUID locataire, @Param("id") UUID id, @Param("le") Instant le);

    @Query("SELECT COUNT(c) " + DU_PROPRIETAIRE + " AND c.revoqueeLe IS NULL AND c.expireLe > :maintenant")
    long actives(@Param("locataire") UUID locataire, @Param("proprietaire") String proprietaire, @Param("maintenant") Instant maintenant);
}
