package ca.vinaitsolution.pci.notification.infrastructure.evenement;

import ca.vinaitsolution.pci.alerte.domaine.evenement.AlerteEmise;
import ca.vinaitsolution.pci.notification.application.commande.PreparerNotificationsCommande;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.PreparerNotificationsGestionnaire;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Prépare les notifications d'une alerte porteur dans la transaction de son émission (MT-08 a, règle 2) : aucune n'est perdue. */
@Component
public class AlerteEmiseEcouteur {

    private final PreparerNotificationsGestionnaire preparation;

    public AlerteEmiseEcouteur(PreparerNotificationsGestionnaire preparation) {
        this.preparation = preparation;
    }

    @EventListener
    public void preparer(AlerteEmise evenement) {
        preparation.traiter(new PreparerNotificationsCommande(evenement.locataire(), TypeNotification.ALERTE_PORTEUR.name()));
    }
}
