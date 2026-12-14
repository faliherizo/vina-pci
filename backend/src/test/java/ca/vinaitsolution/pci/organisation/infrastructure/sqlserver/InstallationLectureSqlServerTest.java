package ca.vinaitsolution.pci.organisation.infrastructure.sqlserver;

import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import ca.vinaitsolution.pci.organisation.doublure.InstallationLectureContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de lecture des installations exécuté sur SQL Server (ST-70 c). */
class InstallationLectureSqlServerTest extends IntegrationSqlServer implements InstallationLectureContrat {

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
