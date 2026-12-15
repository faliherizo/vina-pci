package ca.vinaitsolution.pci.alerte.infrastructure.sqlserver;

import ca.vinaitsolution.pci.alerte.application.port.StatutPorteur;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.doublure.StatutPorteurContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link StatutPorteurContrat} sur SQL Server (ST-70 d) : statut porteur du patient à une date. */
class StatutPorteurSqlServerTest extends IntegrationSqlServer implements StatutPorteurContrat {

    @Autowired
    private PortageRepository portages;

    @Autowired
    private StatutPorteur statut;

    @Override
    public PortageRepository portages() {
        return portages;
    }

    @Override
    public StatutPorteur statut() {
        return statut;
    }
}
