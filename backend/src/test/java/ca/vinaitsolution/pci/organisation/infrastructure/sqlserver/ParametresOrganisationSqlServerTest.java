package ca.vinaitsolution.pci.organisation.infrastructure.sqlserver;

import ca.vinaitsolution.pci.organisation.domaine.port.ParametresOrganisationRepository;
import ca.vinaitsolution.pci.organisation.doublure.ParametresOrganisationContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des paramètres de structure (création puis modification) exécuté sur SQL Server (ST-70 c). */
class ParametresOrganisationSqlServerTest extends IntegrationSqlServer implements ParametresOrganisationContrat {

    @Autowired
    private ParametresOrganisationRepository parametres;

    @Override
    public ParametresOrganisationRepository parametres() {
        return parametres;
    }
}
