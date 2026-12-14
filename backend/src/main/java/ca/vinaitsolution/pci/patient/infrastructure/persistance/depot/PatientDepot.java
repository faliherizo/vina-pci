package ca.vinaitsolution.pci.patient.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.PatientJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA (ADR 0009, ADR 0039) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. La recherche
 * multicritère passe par des {@code Specification} assemblées dans l'adaptateur de lecture.
 */
public interface PatientDepot extends JpaRepository<PatientJpa, PatientJpa.Cle>, JpaSpecificationExecutor<PatientJpa> {

    @Query("SELECT p FROM PatientJpa p WHERE p.locataireId = :locataire AND p.nomChiffre IS NULL ORDER BY p.id")
    List<PatientJpa> nomsEnClair(@Param("locataire") UUID locataire, Pageable lot);

    /** Identités d'un export nominatif (ST-08), bornées par l'appelant. */
    List<PatientJpa> findByLocataireIdAndIdInOrderByIdAsc(UUID locataireId, Collection<UUID> ids, Limit borne);
}
