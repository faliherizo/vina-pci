package ca.vinaitsolution.pci.integration.infrastructure;

import ca.vinaitsolution.pci.integration.application.port.RepriseLecture;
import ca.vinaitsolution.pci.integration.domaine.port.RepriseRepository;
import ca.vinaitsolution.pci.integration.doublure.RepriseContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des rapports de reprise contre PostgreSQL (RLS forcée, portée du tenant). */
class RepriseRepositoryAdaptateurTest extends IntegrationPostgres implements RepriseContrat {

    @Autowired
    private RepriseRepository reprises;

    @Autowired
    private RepriseLecture lecture;

    @Override
    public RepriseRepository reprises() {
        return reprises;
    }

    @Override
    public RepriseLecture lecture() {
        return lecture;
    }
}
