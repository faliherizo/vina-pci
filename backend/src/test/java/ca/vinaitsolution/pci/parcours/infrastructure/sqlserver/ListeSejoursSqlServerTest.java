package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.ListeSejoursContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link ListeSejoursContrat} sur SQL Server (ST-70 d) : HQL de la liste et JPQL du séjour en cours. */
class ListeSejoursSqlServerTest extends IntegrationSqlServer implements ListeSejoursContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private SejourLecture lecture;

    @Autowired
    private RepertoireSejours repertoire;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public SejourLecture lecture() {
        return lecture;
    }

    @Override
    public RepertoireSejours repertoire() {
        return repertoire;
    }
}
