package ca.vinaitsolution.pci.notification.application.commande.gestionnaire;

import ca.vinaitsolution.pci.notification.application.commande.DefinirParametresNotificationCommande;
import ca.vinaitsolution.pci.notification.domaine.entite.ParametresNotification;
import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;

/** Enregistre le choix du canal courriel du tenant (ST-32, R-5). */
public class DefinirParametresNotificationGestionnaire {

    private final ParametresNotificationRepository parametres;

    public DefinirParametresNotificationGestionnaire(ParametresNotificationRepository parametres) {
        this.parametres = parametres;
    }

    public void traiter(DefinirParametresNotificationCommande commande) {
        parametres.enregistrer(new ParametresNotification(commande.locataire(), commande.estCourrielActif()));
    }
}
