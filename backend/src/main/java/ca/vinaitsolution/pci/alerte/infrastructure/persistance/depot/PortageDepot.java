package ca.vinaitsolution.pci.alerte.infrastructure.persistance.depot;

import java.util.Collection;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.PortageJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface PortageDepot extends JpaRepository<PortageJpa, UUID> {

    Optional<PortageJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    Page<PortageJpa> findByLocataireIdAndPatientIdInOrderByDebutDescIdAsc(UUID locataireId, Collection<UUID> patientIds,
                                                                      Pageable pagination);

    /** Portages actifs ce jour : commencés, et non levés ou levés à une date qui ne précède pas ce jour (fin incluse). */
    @Query("SELECT p FROM PortageJpa p WHERE p.locataireId = :locataire AND p.patientId = :patient AND p.debut <= :jour "
            + "AND (p.fin IS NULL OR p.fin >= :jour) ORDER BY p.debut, p.id")
    List<PortageJpa> actifsLe(@Param("locataire") UUID locataire, @Param("patient") UUID patient, @Param("jour") LocalDate jour);
}
