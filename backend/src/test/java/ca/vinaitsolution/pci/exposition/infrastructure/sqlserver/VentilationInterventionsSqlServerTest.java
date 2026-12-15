package ca.vinaitsolution.pci.exposition.infrastructure.sqlserver;

import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.doublure.VentilationInterventionsContrat;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur.VentilationInterventionsAdaptateur;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link VentilationInterventionsContrat} sur SQL Server (ST-70 d) : JPQL par lots de patients, dénombrements par code. */
class VentilationInterventionsSqlServerTest extends IntegrationSqlServer implements VentilationInterventionsContrat {

    @Autowired
    private ExpositionRepository expositions;

    @Autowired
    private VentilationInterventionsAdaptateur ventilation;

    @Override
    public ExpositionRepository expositions() {
        return expositions;
    }

    @Override
    public VentilationInterventions ventilation() {
        return ventilation;
    }
}
