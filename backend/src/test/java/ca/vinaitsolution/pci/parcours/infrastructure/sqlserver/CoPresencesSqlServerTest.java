package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.parcours.application.port.CoPresences;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.CoPresencesContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link CoPresencesContrat} sur SQL Server (ST-70 d) : intervalles calculés par le domaine sur des lectures JPQL paginées. */
class CoPresencesSqlServerTest extends IntegrationSqlServer implements CoPresencesContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private CoPresences coPresences;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public CoPresences coPresences() {
        return coPresences;
    }
}
