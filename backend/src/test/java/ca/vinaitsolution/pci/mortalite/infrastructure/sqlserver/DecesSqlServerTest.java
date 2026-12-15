package ca.vinaitsolution.pci.mortalite.infrastructure.sqlserver;

import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.doublure.DecesContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des décès sur SQL Server (ST-70 d) : registre par période en JPQL, décès actif unique par index filtré. */
class DecesSqlServerTest extends IntegrationSqlServer implements DecesContrat {

    @Autowired
    private DecesRepository depot;

    @Autowired
    private RegistreDeces registre;

    @Override
    public DecesRepository depot() {
        return depot;
    }

    @Override
    public RegistreDeces registre() {
        return registre;
    }
}
