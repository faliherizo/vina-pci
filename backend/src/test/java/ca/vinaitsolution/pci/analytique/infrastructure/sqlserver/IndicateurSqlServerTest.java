package ca.vinaitsolution.pci.analytique.infrastructure.sqlserver;

import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.doublure.IndicateurRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du dépôt des indicateurs sur SQL Server (ST-70 d) : unicité du code garantie par la base. */
class IndicateurSqlServerTest extends IntegrationSqlServer implements IndicateurRepositoryContrat {

    @Autowired
    private IndicateurRepository indicateurs;

    @Override
    public IndicateurRepository indicateurs() {
        return indicateurs;
    }
}
