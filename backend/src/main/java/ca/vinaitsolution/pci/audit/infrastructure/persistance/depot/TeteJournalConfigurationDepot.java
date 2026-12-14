package ca.vinaitsolution.pci.audit.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.audit.infrastructure.persistance.jpa.TeteJournalConfigurationJpa;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

/** Tête de chaîne du journal ; sa création idempotente est portée par {@code JournalConfigurationRepositoryAdaptateur}. */
public interface TeteJournalConfigurationDepot extends JpaRepository<TeteJournalConfigurationJpa, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TeteJournalConfigurationJpa t WHERE t.locataireId = :locataire")
    Optional<TeteJournalConfigurationJpa> verrouiller(@Param("locataire") UUID locataire);
}
