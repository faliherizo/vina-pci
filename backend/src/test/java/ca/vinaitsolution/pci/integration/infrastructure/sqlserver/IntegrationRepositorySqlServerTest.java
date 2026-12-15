package ca.vinaitsolution.pci.integration.infrastructure.sqlserver;

import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;
import ca.vinaitsolution.pci.integration.domaine.port.MessageRepository;
import ca.vinaitsolution.pci.integration.doublure.IntegrationRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link IntegrationRepositoryContrat} sur SQL Server (ST-70 d) : connecteurs, messages et trace sans contenu. */
class IntegrationRepositorySqlServerTest extends IntegrationSqlServer implements IntegrationRepositoryContrat {

    @Autowired
    private ConnecteurRepository connecteurs;

    @Autowired
    private MessageRepository messages;

    @Override
    public ConnecteurRepository connecteurs() {
        return connecteurs;
    }

    @Override
    public MessageRepository messages() {
        return messages;
    }
}
