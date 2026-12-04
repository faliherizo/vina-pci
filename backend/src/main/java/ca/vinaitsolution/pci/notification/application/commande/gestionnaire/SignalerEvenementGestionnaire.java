package ca.vinaitsolution.pci.notification.application.commande.gestionnaire;

import ca.vinaitsolution.pci.notification.application.commande.PreparerNotificationsCommande;
import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;

/**
 * Signale un événement par ses deux canaux (ST-32) : l'avis dans l'application, toujours (R-1) ; les courriels aux destinataires
 * désignés, seulement si le tenant n'a pas désactivé ce canal (R-5).
 */
public class SignalerEvenementGestionnaire {

    private final EmettreAvisGestionnaire avis;
    private final PreparerNotificationsGestionnaire courriels;
    private final ParametresNotificationRepository parametres;

    public SignalerEvenementGestionnaire(EmettreAvisGestionnaire avis, PreparerNotificationsGestionnaire courriels,
                                         ParametresNotificationRepository parametres) {
        this.avis = avis;
        this.courriels = courriels;
        this.parametres = parametres;
    }

    /** Rend le nombre de courriels préparés. */
    public int traiter(PreparerNotificationsCommande commande) {
        avis.traiter(commande);
        if (!parametres.charger(commande.locataire()).estCourrielActif()) {
            return 0;
        }
        return courriels.traiter(commande);
    }
}
