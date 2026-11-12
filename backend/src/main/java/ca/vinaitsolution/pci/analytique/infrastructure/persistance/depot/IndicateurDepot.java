package ca.vinaitsolution.pci.analytique.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa.IndicateurJpa;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface IndicateurDepot extends JpaRepository<IndicateurJpa, UUID> {

    Optional<IndicateurJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    boolean existsByLocataireIdAndCode(UUID locataireId, String code);

    List<IndicateurJpa> findByLocataireIdOrderByCodeAsc(UUID locataireId, Pageable borne);
}
