package ca.vinaitsolution.pci.exposition.infrastructure;

import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.doublure.VentilationInterventionsContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de la ventilation par intervention contre Spring Data JPA et PostgreSQL réel, sous RLS (ST-21, ADR 0033). */
class VentilationInterventionsAdaptateurTest extends IntegrationPostgres implements VentilationInterventionsContrat {

    @Autowired
    private ExpositionRepository expositions;

    @Autowired
    private VentilationInterventions ventilation;

    @Override
    public ExpositionRepository expositions() {
        return expositions;
    }

    @Override
    public VentilationInterventions ventilation() {
        return ventilation;
    }
}
