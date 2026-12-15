package ca.vinaitsolution.pci.notification.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.NotificationJpa;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface NotificationDepot extends JpaRepository<NotificationJpa, NotificationJpa.Cle> {

    /**
     * Lot en attente, verrouillé : deux instances de l'API n'expédient jamais la même notification. Verrou d'écriture JPA dont le
     * délai {@code -2} ({@code LockOptions.SKIP_LOCKED}) passe les lignes déjà réservées : Hibernate le traduit par
     * {@code FOR UPDATE SKIP LOCKED} sur PostgreSQL et par {@code UPDLOCK, ROWLOCK, READPAST} sur SQL Server (ST-70 d).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2"))
    List<NotificationJpa> findByLocataireIdAndSuiviStatutOrderByPrepareeAscIdAsc(UUID locataireId, String statut, Limit limite);

    @Query("SELECT n FROM NotificationJpa n WHERE n.locataireId = :locataire ORDER BY n.preparee DESC, n.id")
    Page<NotificationJpa> recentes(@Param("locataire") UUID locataire, Pageable page);
}
