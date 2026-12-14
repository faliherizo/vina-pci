package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.VentilationSejoursContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link VentilationSejoursContrat} sur SQL Server (ST-70 d) : agrégats HQL des patients-jours par axe, lecture des valeurs par lots. */
class VentilationSejoursSqlServerTest extends IntegrationSqlServer implements VentilationSejoursContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private VentilationSejours ventilation;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public VentilationSejours ventilation() {
        return ventilation;
    }
}
