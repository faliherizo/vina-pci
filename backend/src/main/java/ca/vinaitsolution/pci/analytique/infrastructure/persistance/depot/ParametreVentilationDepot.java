package ca.vinaitsolution.pci.analytique.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa.ParametreVentilationJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Spring Data JPA (ADR 0009) : la clé est le tenant ; la RLS reste le second rideau. */
public interface ParametreVentilationDepot extends JpaRepository<ParametreVentilationJpa, UUID> {
}
