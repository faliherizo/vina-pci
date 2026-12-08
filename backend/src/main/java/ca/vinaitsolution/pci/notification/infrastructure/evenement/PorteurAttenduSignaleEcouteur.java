package ca.vinaitsolution.pci.notification.infrastructure.evenement;

import ca.vinaitsolution.pci.notification.application.commande.PreparerNotificationsCommande;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.SignalerEvenementGestionnaire;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import ca.vinaitsolution.pci.parcours.domaine.evenement.PorteurAttenduSignale;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Prépare l'avis (et les courriels si le canal est actif) d'un porteur attendu en clinique (ST-51), dans l'unité de travail du
 * message eRDV : aucun avis perdu, aucun avis pour un message mis en exception.
 */
@Component
public class PorteurAttenduSignaleEcouteur {

    private final SignalerEvenementGestionnaire preparation;

    public PorteurAttenduSignaleEcouteur(SignalerEvenementGestionnaire preparation) {
        this.preparation = preparation;
    }

    @EventListener
    public void preparer(PorteurAttenduSignale evenement) {
        preparation.traiter(new PreparerNotificationsCommande(evenement.locataire(), TypeNotification.PORTEUR_ATTENDU.name()));
    }
}
