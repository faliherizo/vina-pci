package ca.vinaitsolution.pci.notification.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.entite.ParametresNotification;

/** Paramètres des notifications du tenant (ST-32, R-5) ; un tenant sans paramètres reçoit les valeurs par défaut. */
public interface ParametresNotificationRepository {

    ParametresNotification charger(LocataireId locataire);

    void enregistrer(ParametresNotification parametres);
}
