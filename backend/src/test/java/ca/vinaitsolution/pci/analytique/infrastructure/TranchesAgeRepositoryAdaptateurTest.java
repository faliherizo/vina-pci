package ca.vinaitsolution.pci.analytique.infrastructure;

import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;
import ca.vinaitsolution.pci.analytique.doublure.TranchesAgeRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des tranches d'âge contre l'adaptateur JPA et PostgreSQL réel, sous RLS (ST-36 b). */
class TranchesAgeRepositoryAdaptateurTest extends IntegrationPostgres implements TranchesAgeRepositoryContrat {

    @Autowired
    private TranchesAgeRepository tranches;

    @Override
    public TranchesAgeRepository tranches() {
        return tranches;
    }
}
