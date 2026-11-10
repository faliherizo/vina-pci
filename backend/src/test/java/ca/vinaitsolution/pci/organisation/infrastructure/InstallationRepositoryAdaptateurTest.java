package ca.vinaitsolution.pci.organisation.infrastructure;

import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import ca.vinaitsolution.pci.organisation.doublure.InstallationRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

class InstallationRepositoryAdaptateurTest extends IntegrationPostgres implements InstallationRepositoryContrat {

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
