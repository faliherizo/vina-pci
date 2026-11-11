package ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.jpa.ResultatJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes dérivées toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface ResultatDepot extends JpaRepository<ResultatJpa, UUID> {

    Optional<ResultatJpa> findByLocataireIdAndSystemeSourceAndIdentifiantSource(UUID locataireId, String systemeSource,
                                                                                String identifiantSource);

    Page<ResultatJpa> findByLocataireIdAndPatientIdOrderByRecuLeDescIdAsc(UUID locataireId, UUID patientId,
                                                                          Pageable pagination);
}
