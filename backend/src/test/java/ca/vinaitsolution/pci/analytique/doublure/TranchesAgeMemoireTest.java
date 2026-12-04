package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;

/** Le contrat des tranches d'âge exécuté contre la doublure en mémoire (ST-36 b). */
class TranchesAgeMemoireTest implements TranchesAgeRepositoryContrat {

    private final TranchesAgeMemoire memoire = new TranchesAgeMemoire();

    @Override
    public TranchesAgeRepository tranches() {
        return memoire;
    }
}
