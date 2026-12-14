package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.parcours.application.port.OccupationUnites;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.OccupationUnitesContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link OccupationUnitesContrat} sur SQL Server (ST-70 d) : présences par unité en JPQL, curseur et lots bornés. */
class OccupationUnitesSqlServerTest extends IntegrationSqlServer implements OccupationUnitesContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private OccupationUnites occupation;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public OccupationUnites occupation() {
        return occupation;
    }
}
