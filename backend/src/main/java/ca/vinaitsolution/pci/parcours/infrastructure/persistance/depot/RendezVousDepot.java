package ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.RendezVousJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA (ST-51, ADR 0009) : requêtes toujours filtrées par tenant, en JPQL portable (ADR 0039) ; la RLS reste le second
 * rideau. Un porteur attendu est un rendez-vous prévu dont la version courante a été signalée.
 */
public interface RendezVousDepot extends JpaRepository<RendezVousJpa, UUID> {

    String ATTENDUS = "FROM RendezVousJpa r WHERE r.locataireId = :locataire AND r.statut = 'PREVU' "
            + "AND r.versionSignalee = r.version AND r.debut >= :apartir";

    Optional<RendezVousJpa> findByLocataireIdAndSystemeSourceAndIdentifiantSource(UUID locataireId, String systemeSource,
                                                                                  String identifiantSource);

    @Query(value = "SELECT r " + ATTENDUS + " ORDER BY r.debut, r.id", countQuery = "SELECT COUNT(r) " + ATTENDUS)
    Page<RendezVousJpa> attendus(@Param("locataire") UUID locataire, @Param("apartir") LocalDateTime apartir, Pageable page);

    @Query(value = "SELECT r " + ATTENDUS + " AND r.installationId IN :installations ORDER BY r.debut, r.id",
            countQuery = "SELECT COUNT(r) " + ATTENDUS + " AND r.installationId IN :installations")
    Page<RendezVousJpa> attendusDans(@Param("locataire") UUID locataire, @Param("apartir") LocalDateTime apartir,
                                     @Param("installations") Collection<UUID> installations, Pageable page);
}
