package ca.vinaitsolution.pci.analytique.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa.ExerciceFinancierJpa;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface ExerciceFinancierDepot extends JpaRepository<ExerciceFinancierJpa, UUID> {

    Optional<ExerciceFinancierJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    Optional<ExerciceFinancierJpa> findByLocataireIdAndNom(UUID locataireId, String nom);

    List<ExerciceFinancierJpa> findByLocataireIdOrderByNomDesc(UUID locataireId, Pageable borne);
}
