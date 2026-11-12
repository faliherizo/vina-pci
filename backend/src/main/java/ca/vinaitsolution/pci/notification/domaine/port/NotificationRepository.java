package ca.vinaitsolution.pci.notification.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.entite.Notification;

import java.util.List;

/** Boîte d'envoi du tenant. */
public interface NotificationRepository {

    void ajouter(Notification notification);

    /** Notifications en attente, les plus anciennes d'abord, au plus {@code limite}. */
    List<Notification> enAttente(LocataireId locataire, int limite);

    void mettreAJour(Notification notification);
}
