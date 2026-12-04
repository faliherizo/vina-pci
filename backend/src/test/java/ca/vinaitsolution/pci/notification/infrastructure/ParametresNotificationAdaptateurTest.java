package ca.vinaitsolution.pci.notification.infrastructure;

import ca.vinaitsolution.pci.notification.doublure.ParametresNotificationContrat;
import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Adaptateur Spring Data des paramètres des notifications sur PostgreSQL réel (ST-32). */
class ParametresNotificationAdaptateurTest extends IntegrationPostgres implements ParametresNotificationContrat {

    @Autowired
    private ParametresNotificationRepository parametres;

    @Override
    public ParametresNotificationRepository parametres() {
        return parametres;
    }
}
