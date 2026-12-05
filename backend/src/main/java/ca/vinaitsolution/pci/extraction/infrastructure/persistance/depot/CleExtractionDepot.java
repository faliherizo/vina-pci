package ca.vinaitsolution.pci.extraction.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa.CleExtractionJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

/** Clés d'extraction du tenant (ST-45) en JPQL portable (ADR 0039). */
public interface CleExtractionDepot extends JpaRepository<CleExtractionJpa, CleExtractionJpa.Cle> {

    String DU_PROPRIETAIRE = "FROM CleExtractionJpa c WHERE c.locataireId = :locataire AND c.proprietaire = :proprietaire";

    @Query(value = "SELECT c " + DU_PROPRIETAIRE + " ORDER BY c.emiseLe DESC, c.id", countQuery = "SELECT COUNT(c) " + DU_PROPRIETAIRE)
    Page<CleExtractionJpa> duProprietaire(@Param("locataire") UUID locataire, @Param("proprietaire") String proprietaire, Pageable page);
}
