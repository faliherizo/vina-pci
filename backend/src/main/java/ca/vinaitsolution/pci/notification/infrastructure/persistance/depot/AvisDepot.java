package ca.vinaitsolution.pci.notification.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.AvisJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/** Avis du tenant (ST-32) en JPQL portable (ADR 0039). */
public interface AvisDepot extends JpaRepository<AvisJpa, AvisJpa.Cle> {

    String VISIBLES = "FROM AvisJpa a WHERE a.locataireId = :locataire AND a.type IN :types";

    @Query(value = "SELECT a " + VISIBLES + " ORDER BY a.emisLe DESC, a.id", countQuery = "SELECT COUNT(a) " + VISIBLES)
    Page<AvisJpa> visibles(@Param("locataire") UUID locataire, @Param("types") Set<String> types, Pageable page);

    /** Avis visibles émis après le repère du lecteur et qu'il n'a pas lus un à un. */
    @Query("SELECT COUNT(a) " + VISIBLES + " AND a.emisLe > :depuis AND NOT EXISTS (SELECT l FROM LectureAvisJpa l"
            + " WHERE l.locataireId = a.locataireId AND l.avisId = a.id AND l.sujet = :sujet)")
    long nonLus(@Param("locataire") UUID locataire, @Param("types") Set<String> types, @Param("sujet") String sujet,
                @Param("depuis") Instant depuis);
}
