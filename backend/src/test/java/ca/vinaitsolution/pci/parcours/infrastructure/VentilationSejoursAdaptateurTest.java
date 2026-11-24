package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.VentilationSejoursContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de la ventilation des séjours contre l'adaptateur JdbcClient et PostgreSQL réel, sous RLS (ST-16 b, ADR 0027). */
class VentilationSejoursAdaptateurTest extends IntegrationPostgres implements VentilationSejoursContrat {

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
