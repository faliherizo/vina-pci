package ca.vinaitsolution.pci.laboratoire.infrastructure.sqlserver;

import ca.vinaitsolution.pci.laboratoire.application.port.LaboratoireLecture;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ParametresLaboratoireRepository;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ResultatRepository;
import ca.vinaitsolution.pci.laboratoire.doublure.LaboratoireRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link LaboratoireRepositoryContrat} sur SQL Server (ST-70 d) : résultats, versions (organismes en XML) et paramètres. */
class LaboratoireSqlServerTest extends IntegrationSqlServer implements LaboratoireRepositoryContrat {

    @Autowired
    private ResultatRepository resultats;

    @Autowired
    private ParametresLaboratoireRepository parametres;

    @Autowired
    private LaboratoireLecture lecture;

    @Override
    public ResultatRepository resultats() {
        return resultats;
    }

    @Override
    public ParametresLaboratoireRepository parametres() {
        return parametres;
    }

    @Override
    public LaboratoireLecture lecture() {
        return lecture;
    }
}
