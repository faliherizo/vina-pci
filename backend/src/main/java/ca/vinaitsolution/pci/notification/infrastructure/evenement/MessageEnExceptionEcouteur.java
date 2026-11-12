package ca.vinaitsolution.pci.notification.infrastructure.evenement;

import ca.vinaitsolution.pci.integration.domaine.evenement.MessageEnException;
import ca.vinaitsolution.pci.notification.application.commande.PreparerNotificationsCommande;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.PreparerNotificationsGestionnaire;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Prépare les notifications d'un message d'interface mis en exception (MT-08 a, règle 2), dans la transaction de sa consignation. */
@Component
public class MessageEnExceptionEcouteur {

    private final PreparerNotificationsGestionnaire preparation;

    public MessageEnExceptionEcouteur(PreparerNotificationsGestionnaire preparation) {
        this.preparation = preparation;
    }

    @EventListener
    public void preparer(MessageEnException evenement) {
        preparation.traiter(new PreparerNotificationsCommande(evenement.locataire(), TypeNotification.MESSAGE_EN_EXCEPTION.name()));
    }
}
