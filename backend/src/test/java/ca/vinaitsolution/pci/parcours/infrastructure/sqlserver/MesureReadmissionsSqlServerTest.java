package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.parcours.application.port.MesureReadmissions;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.MesureReadmissionsContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link MesureReadmissionsContrat} sur SQL Server (ST-70 d) : séjours index et première réadmission en HQL (sous-requête not exists à la place d'une jointure latérale). */
class MesureReadmissionsSqlServerTest extends IntegrationSqlServer implements MesureReadmissionsContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private MesureReadmissions mesure;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public MesureReadmissions mesure() {
        return mesure;
    }
}
