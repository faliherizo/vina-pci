package ca.vinaitsolution.pci.notification.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.entite.Notification;
import ca.vinaitsolution.pci.notification.domaine.port.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Réservation du lot à expédier par une base réelle (ST-70 d) : une notification réservée par une transaction en cours est passée
 * par une autre instance de l'API, sans attente ni double envoi. Exécuté sur PostgreSQL ({@code SKIP LOCKED}) et sur SQL Server
 * ({@code READPAST}) ; la doublure en mémoire n'a pas de verrou à éprouver.
 */
public interface ReservationNotificationsContrat {

    NotificationRepository notifications();

    PlatformTransactionManager transactions();

    @Test
    default void doitPasserLesNotificationsDejaReserveesParUneAutreInstance() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Instant avant = NotificationFabrique.MAINTENANT.minusSeconds(60);
        notifications().ajouter(NotificationFabrique.preparee(locataire, "premiere@exemple.ca", avant));
        notifications().ajouter(NotificationFabrique.preparee(locataire, "seconde@exemple.ca", NotificationFabrique.MAINTENANT));
        TransactionTemplate instance = new TransactionTemplate(transactions());

        // Act
        List<Notification> autreInstance = instance.execute(reservation -> {
            notifications().enAttente(locataire, 1);
            return CompletableFuture.supplyAsync(() -> instance.execute(autre -> notifications().enAttente(locataire, 10))).join();
        });

        // Assert
        assertThat(autreInstance).extracting(notification -> notification.identite().destinataire().valeur())
                .containsExactly("seconde@exemple.ca");
    }
}
