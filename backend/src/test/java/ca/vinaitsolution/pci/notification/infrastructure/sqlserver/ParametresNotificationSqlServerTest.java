package ca.vinaitsolution.pci.notification.infrastructure.sqlserver;

import ca.vinaitsolution.pci.notification.doublure.ParametresNotificationContrat;
import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des paramètres des notifications sur SQL Server (ST-70 d). */
class ParametresNotificationSqlServerTest extends IntegrationSqlServer implements ParametresNotificationContrat {

    @Autowired
    private ParametresNotificationRepository parametres;

    @Override
    public ParametresNotificationRepository parametres() {
        return parametres;
    }
}
