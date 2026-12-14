package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.SejourRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des séjours sur SQL Server (ST-70 d) : séjour, mouvements ordonnés et contexte clinique. */
class SejourRepositorySqlServerTest extends IntegrationSqlServer implements SejourRepositoryContrat {

    @Autowired
    private SejourRepository sejours;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }
}
