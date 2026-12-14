package ca.vinaitsolution.pci.organisation.infrastructure.sqlserver;

import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import ca.vinaitsolution.pci.organisation.doublure.InstallationRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des installations et unités (unicité, clientèle, isolement) exécuté sur SQL Server (ST-70 c). */
class InstallationRepositorySqlServerTest extends IntegrationSqlServer implements InstallationRepositoryContrat {

    @Autowired
    private InstallationRepository installations;

    @Autowired
    private UniteRepository unites;

    @Override
    public InstallationRepository installations() {
        return installations;
    }

    @Override
    public UniteRepository unites() {
        return unites;
    }
}
