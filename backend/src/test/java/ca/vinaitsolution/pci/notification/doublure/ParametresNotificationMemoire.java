package ca.vinaitsolution.pci.notification.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.entite.ParametresNotification;
import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;

import java.util.HashMap;
import java.util.Map;

/** Doublure des paramètres des notifications (ST-32) ; même contrat que l'adaptateur. */
public final class ParametresNotificationMemoire implements ParametresNotificationRepository {

    private final Map<LocataireId, ParametresNotification> parTenant = new HashMap<>();

    @Override
    public ParametresNotification charger(LocataireId locataire) {
        return parTenant.getOrDefault(locataire, ParametresNotification.parDefaut(locataire));
    }

    @Override
    public void enregistrer(ParametresNotification parametres) {
        parTenant.put(parametres.locataire(), parametres);
    }
}
