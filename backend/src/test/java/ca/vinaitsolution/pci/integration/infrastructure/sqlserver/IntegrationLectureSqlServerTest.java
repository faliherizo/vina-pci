package ca.vinaitsolution.pci.integration.infrastructure.sqlserver;

import ca.vinaitsolution.pci.integration.application.port.IntegrationLecture;
import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;
import ca.vinaitsolution.pci.integration.domaine.port.MessageRepository;
import ca.vinaitsolution.pci.integration.doublure.IntegrationLectureContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link IntegrationLectureContrat} sur SQL Server (ST-70 d), sous la portée du tenant. */
class IntegrationLectureSqlServerTest extends IntegrationSqlServer implements IntegrationLectureContrat {

    @Autowired
    private ConnecteurRepository connecteurs;

    @Autowired
    private MessageRepository messages;

    @Autowired
    private IntegrationLecture lecture;

    @Override
    public ConnecteurRepository connecteurs() {
        return connecteurs;
    }

    @Override
    public MessageRepository messages() {
        return messages;
    }

    @Override
    public IntegrationLecture lecture() {
        return lecture;
    }
}
