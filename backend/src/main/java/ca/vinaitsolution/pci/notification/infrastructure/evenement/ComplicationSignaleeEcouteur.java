package ca.vinaitsolution.pci.notification.infrastructure.evenement;

import ca.vinaitsolution.pci.evenement.domaine.evenement.ComplicationSignalee;
import ca.vinaitsolution.pci.notification.application.commande.PreparerNotificationsCommande;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.PreparerNotificationsGestionnaire;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Prépare les notifications d'une complication dans la transaction de sa saisie (ST-23, H-4) : aucune n'est perdue. */
@Component
public class ComplicationSignaleeEcouteur {

    private final PreparerNotificationsGestionnaire preparation;

    public ComplicationSignaleeEcouteur(PreparerNotificationsGestionnaire preparation) {
        this.preparation = preparation;
    }

    @EventListener
    public void preparer(ComplicationSignalee evenement) {
        preparation.traiter(new PreparerNotificationsCommande(evenement.locataire(), TypeNotification.COMPLICATION.name()));
    }
}
