package ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.InstantaneLecture;
import ca.vinaitsolution.pci.commun.infrastructure.sgbd.InstantaneLectureContrat;
import ca.vinaitsolution.pci.notification.application.port.NotificationLecture;
import ca.vinaitsolution.pci.notification.domaine.port.NotificationRepository;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Instantané de lecture sur PostgreSQL réel : {@code REPEATABLE READ} (MVCC). */
class InstantaneLecturePostgresqlTest extends IntegrationPostgres implements InstantaneLectureContrat {

    @Autowired
    private InstantaneLecture instantane;

    @Autowired
    private NotificationRepository notifications;

    @Autowired
    private NotificationLecture lecture;

    @Override
    public InstantaneLecture instantane() {
        return instantane;
    }

    @Override
    public NotificationRepository notifications() {
        return notifications;
    }

    @Override
    public NotificationLecture lecture() {
        return lecture;
    }
}
