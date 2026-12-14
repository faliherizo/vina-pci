package ca.vinaitsolution.pci.extraction.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa.CompteOdbcJpa;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Comptes ODBC actifs du tenant (ST-74) en JPQL portable (ADR 0039). */
public interface CompteOdbcDepot extends JpaRepository<CompteOdbcJpa, CompteOdbcJpa.Cle> {

    @Query("SELECT c FROM CompteOdbcJpa c WHERE c.locataireId = :locataire AND c.revoqueLe IS NULL ORDER BY c.creeLe, c.nomRole")
    List<CompteOdbcJpa> actifs(@Param("locataire") UUID locataire, Pageable borne);

    @Query("SELECT c FROM CompteOdbcJpa c WHERE c.locataireId = :locataire AND c.nomRole = :nom AND c.revoqueLe IS NULL")
    Optional<CompteOdbcJpa> actif(@Param("locataire") UUID locataire, @Param("nom") String nom);
}
