package ca.vinaitsolution.pci.integration.infrastructure.sqlserver;

import ca.vinaitsolution.pci.integration.application.port.RepriseLecture;
import ca.vinaitsolution.pci.integration.domaine.port.RepriseRepository;
import ca.vinaitsolution.pci.integration.doublure.RepriseContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link RepriseContrat} sur SQL Server (ST-70 d) : rapports de reprise du système maison et lignes rejetées. */
class RepriseSqlServerTest extends IntegrationSqlServer implements RepriseContrat {

    @Autowired
    private RepriseRepository reprises;

    @Autowired
    private RepriseLecture lecture;

    @Override
    public RepriseRepository reprises() {
        return reprises;
    }

    @Override
    public RepriseLecture lecture() {
        return lecture;
    }
}
