package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.parcours.application.port.RendezVousLecture;
import ca.vinaitsolution.pci.parcours.domaine.port.RendezVousRepository;
import ca.vinaitsolution.pci.parcours.doublure.RendezVousRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des rendez-vous (ST-51) sur SQL Server (ST-70 d), sous la politique de sécurité du tenant. */
class RendezVousSqlServerTest extends IntegrationSqlServer implements RendezVousRepositoryContrat {

    @Autowired
    private RendezVousRepository rendezVous;

    @Autowired
    private RendezVousLecture lecture;

    @Override
    public RendezVousRepository rendezVous() {
        return rendezVous;
    }

    @Override
    public RendezVousLecture lecture() {
        return lecture;
    }
}
