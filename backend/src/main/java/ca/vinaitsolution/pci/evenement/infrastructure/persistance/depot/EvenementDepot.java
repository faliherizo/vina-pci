package ca.vinaitsolution.pci.evenement.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.evenement.infrastructure.persistance.jpa.EvenementJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface EvenementDepot extends JpaRepository<EvenementJpa, UUID> {

    @Query("SELECT e FROM EvenementJpa e WHERE e.locataireId = :locataire AND e.patientId = :patient ORDER BY e.moment DESC, e.id DESC")
    Page<EvenementJpa> duPatient(@Param("locataire") UUID locataire, @Param("patient") UUID patient, Pageable page);
}
