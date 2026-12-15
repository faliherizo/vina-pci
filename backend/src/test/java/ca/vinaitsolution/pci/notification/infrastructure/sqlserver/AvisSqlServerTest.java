package ca.vinaitsolution.pci.notification.infrastructure.sqlserver;

import ca.vinaitsolution.pci.notification.application.port.AvisLecture;
import ca.vinaitsolution.pci.notification.doublure.AvisContrat;
import ca.vinaitsolution.pci.notification.domaine.port.AvisRepository;
import ca.vinaitsolution.pci.notification.domaine.port.LecturesAvisRepository;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des avis dans l'application sur SQL Server, sous la politique d'isolation (ST-70 d). */
class AvisSqlServerTest extends IntegrationSqlServer implements AvisContrat {

    @Autowired
    private AvisRepository avis;

    @Autowired
    private LecturesAvisRepository lectures;

    @Autowired
    private AvisLecture lecture;

    @Override
    public AvisRepository avis() {
        return avis;
    }

    @Override
    public LecturesAvisRepository lectures() {
        return lectures;
    }

    @Override
    public AvisLecture lecture() {
        return lecture;
    }
}
