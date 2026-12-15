package ca.vinaitsolution.pci.retention.infrastructure.sqlserver;

import ca.vinaitsolution.pci.retention.application.port.PurgeLecture;
import ca.vinaitsolution.pci.retention.domaine.port.RegistrePurgesRepository;
import ca.vinaitsolution.pci.retention.doublure.RegistrePurgesContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du registre des purges sur SQL Server (ST-70 d), sous la politique d'isolation. */
class RegistrePurgesSqlServerTest extends IntegrationSqlServer implements RegistrePurgesContrat {

    @Autowired
    private RegistrePurgesRepository registre;

    @Autowired
    private PurgeLecture lecture;

    @Override
    public RegistrePurgesRepository registre() {
        return registre;
    }

    @Override
    public PurgeLecture lecture() {
        return lecture;
    }
}
