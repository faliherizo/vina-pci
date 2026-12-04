package ca.vinaitsolution.pci.notification.application.requete.gestionnaire;

import ca.vinaitsolution.pci.notification.application.requete.LireParametresNotificationRequete;
import ca.vinaitsolution.pci.notification.application.vue.ParametresNotificationVue;
import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;

import java.util.Optional;

/** Paramètres des notifications du tenant, valeurs par défaut comprises (ST-32, R-5). */
public class LireParametresNotificationGestionnaire {

    private final ParametresNotificationRepository parametres;

    public LireParametresNotificationGestionnaire(ParametresNotificationRepository parametres) {
        this.parametres = parametres;
    }

    /** Toujours présents (valeurs par défaut comprises). */
    public Optional<ParametresNotificationVue> traiter(LireParametresNotificationRequete requete) {
        return Optional.of(new ParametresNotificationVue(parametres.charger(requete.locataire()).estCourrielActif()));
    }
}
