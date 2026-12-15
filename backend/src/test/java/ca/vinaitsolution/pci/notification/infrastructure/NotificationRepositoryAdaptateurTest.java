package ca.vinaitsolution.pci.notification.infrastructure;

import ca.vinaitsolution.pci.notification.application.port.NotificationLecture;
import ca.vinaitsolution.pci.notification.domaine.port.NotificationRepository;
import ca.vinaitsolution.pci.notification.doublure.NotificationRepositoryContrat;
import ca.vinaitsolution.pci.notification.doublure.ReservationNotificationsContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;

/** Contrats de la boîte d'envoi et de la réservation du lot contre Spring Data JPA et PostgreSQL (RLS forcée). */
class NotificationRepositoryAdaptateurTest extends IntegrationPostgres implements NotificationRepositoryContrat, ReservationNotificationsContrat {

    @Autowired
    private NotificationRepository notifications;

    @Autowired
    private NotificationLecture lecture;

    @Autowired
    private PlatformTransactionManager transactions;

    @Override
    public NotificationRepository notifications() {
        return notifications;
    }

    @Override
    public NotificationLecture lecture() {
        return lecture;
    }

    @Override
    public PlatformTransactionManager transactions() {
        return transactions;
    }
}
