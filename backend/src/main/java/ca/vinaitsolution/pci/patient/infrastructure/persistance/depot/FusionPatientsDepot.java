package ca.vinaitsolution.pci.patient.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.FusionPatientsJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009, ADR 0039) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface FusionPatientsDepot extends JpaRepository<FusionPatientsJpa, FusionPatientsJpa.Cle> {

    @Query("SELECT f FROM FusionPatientsJpa f WHERE f.locataireId = :locataire AND f.absorbeId = :absorbe AND f.defaiteLe IS NULL")
    Optional<FusionPatientsJpa> activeAbsorbant(@Param("locataire") UUID locataire, @Param("absorbe") UUID absorbe);

    @Query("SELECT f FROM FusionPatientsJpa f WHERE f.locataireId = :locataire AND (f.survivantId = :patient OR f.absorbeId = :patient)"
            + " ORDER BY f.appliqueeLe DESC, f.id")
    List<FusionPatientsJpa> fusionsDe(@Param("locataire") UUID locataire, @Param("patient") UUID patient, Limit limite);

    @Query("SELECT f.absorbeId FROM FusionPatientsJpa f WHERE f.locataireId = :locataire AND f.survivantId IN :survivants"
            + " AND f.defaiteLe IS NULL ORDER BY f.appliqueeLe, f.absorbeId")
    List<UUID> absorbesActifs(@Param("locataire") UUID locataire, @Param("survivants") Collection<UUID> survivants);
}
