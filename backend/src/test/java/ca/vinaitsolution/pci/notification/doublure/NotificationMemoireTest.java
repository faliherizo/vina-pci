package ca.vinaitsolution.pci.notification.doublure;

import ca.vinaitsolution.pci.notification.application.port.NotificationLecture;
import ca.vinaitsolution.pci.notification.domaine.port.NotificationRepository;

/** Le contrat exécuté contre la doublure en mémoire. */
class NotificationMemoireTest implements NotificationRepositoryContrat {

    private final NotificationMemoire memoire = new NotificationMemoire();

    @Override
    public NotificationRepository notifications() {
        return memoire;
    }

    @Override
    public NotificationLecture lecture() {
        return memoire;
    }
}
