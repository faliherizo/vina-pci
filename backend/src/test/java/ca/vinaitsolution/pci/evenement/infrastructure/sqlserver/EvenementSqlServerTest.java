package ca.vinaitsolution.pci.evenement.infrastructure.sqlserver;

import ca.vinaitsolution.pci.evenement.application.port.EvenementLecture;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.evenement.doublure.EvenementRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des événements de la fiche patient sur SQL Server (ST-70 d). */
class EvenementSqlServerTest extends IntegrationSqlServer implements EvenementRepositoryContrat {

    @Autowired
    private EvenementRepository evenements;

    @Autowired
    private EvenementLecture lecture;

    @Override
    public EvenementRepository evenements() {
        return evenements;
    }

    @Override
    public EvenementLecture lecture() {
        return lecture;
    }
}
