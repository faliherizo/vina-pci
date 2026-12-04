package ca.vinaitsolution.pci.notification.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.LectureAvisJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

/** Lectures des avis (ST-32). */
public interface LectureAvisDepot extends JpaRepository<LectureAvisJpa, LectureAvisJpa.Cle> {

    /** Parmi ces avis (une page au plus), ceux que le lecteur a lus un à un. */
    @Query("SELECT l.avisId FROM LectureAvisJpa l WHERE l.locataireId = :locataire AND l.sujet = :sujet AND l.avisId IN :avis")
    Set<UUID> lusParmi(@Param("locataire") UUID locataire, @Param("sujet") String sujet, @Param("avis") Collection<UUID> avis);
}
