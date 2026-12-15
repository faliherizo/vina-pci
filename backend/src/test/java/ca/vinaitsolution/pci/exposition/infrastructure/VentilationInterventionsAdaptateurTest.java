package ca.vinaitsolution.pci.exposition.infrastructure;

import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.doublure.VentilationInterventionsContrat;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur.VentilationInterventionsAdaptateur;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link VentilationInterventionsContrat} contre l'adaptateur JPQL et PostgreSQL réel, sous RLS. */
class VentilationInterventionsAdaptateurTest extends IntegrationPostgres implements VentilationInterventionsContrat {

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
