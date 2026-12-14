package ca.vinaitsolution.pci.organisation.infrastructure;

import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import ca.vinaitsolution.pci.organisation.doublure.InstallationLectureContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

class InstallationLectureAdaptateurTest extends IntegrationPostgres implements InstallationLectureContrat {

    @Autowired
    private InstallationLecture lecture;

    @Autowired
    private InstallationRepository installations;

    @Autowired
    private UniteRepository unites;

    @Override
    public InstallationLecture lecture() {
        return lecture;
    }

    @Override
    public InstallationRepository installations() {
        return installations;
    }

    @Override
    public UniteRepository unites() {
        return unites;
    }
}
