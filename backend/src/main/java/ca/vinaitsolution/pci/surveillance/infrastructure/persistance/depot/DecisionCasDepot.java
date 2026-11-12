package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.DecisionCasJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Historique d'un cas, borné à 200 décisions, de la plus ancienne à la plus récente (CA-8). */
public interface DecisionCasDepot extends JpaRepository<DecisionCasJpa, UUID> {

    List<DecisionCasJpa> findFirst200ByLocataireIdAndCasIdOrderByDecideLeAscIdAsc(UUID locataireId, UUID casId);
}
