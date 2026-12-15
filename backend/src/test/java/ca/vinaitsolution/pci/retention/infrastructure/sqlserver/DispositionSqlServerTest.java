package ca.vinaitsolution.pci.retention.infrastructure.sqlserver;

import ca.vinaitsolution.pci.retention.application.port.DispositionLecture;
import ca.vinaitsolution.pci.retention.domaine.port.DispositionRepository;
import ca.vinaitsolution.pci.retention.doublure.DispositionRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des demandes de disposition sur SQL Server (ST-70 d) : politique d'isolation, approbation par une autre personne. */
class DispositionSqlServerTest extends IntegrationSqlServer implements DispositionRepositoryContrat {

    @Autowired
    private DispositionRepository dispositions;

    @Autowired
    private DispositionLecture lecture;

    @Override
    public DispositionRepository dispositions() {
        return dispositions;
    }

    @Override
    public DispositionLecture lecture() {
        return lecture;
    }
}
