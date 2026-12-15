package ca.vinaitsolution.pci.integration.infrastructure;

import ca.vinaitsolution.pci.integration.application.port.IntegrationLecture;
import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;
import ca.vinaitsolution.pci.integration.domaine.port.MessageRepository;
import ca.vinaitsolution.pci.integration.doublure.IntegrationLectureContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link IntegrationLectureContrat} sur Spring Data JPA et PostgreSQL réel, sous la portée du tenant. */
class IntegrationLectureAdaptateurTest extends IntegrationPostgres implements IntegrationLectureContrat {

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
