package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.parcours.application.port.PresenceSejours;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.PresenceSejoursContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link PresenceSejoursContrat} sur SQL Server (ST-70 d) : agrégat HQL des patients-jours, sous la portée du tenant. */
class PresenceSejoursSqlServerTest extends IntegrationSqlServer implements PresenceSejoursContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private PresenceSejours presence;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public PresenceSejours presence() {
        return presence;
    }
}
