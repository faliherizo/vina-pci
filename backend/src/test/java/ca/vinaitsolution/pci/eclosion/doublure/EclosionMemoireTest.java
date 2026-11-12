package ca.vinaitsolution.pci.eclosion.doublure;

import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;

/** Le contrat des dépôts exécuté contre la doublure en mémoire. */
class EclosionMemoireTest implements EclosionRepositoryContrat {

    private final EclosionMemoire memoire = new EclosionMemoire();

    @Override
    public EclosionRepository eclosions() {
        return memoire;
    }

    @Override
    public ParametresEclosionRepository parametres() {
        return memoire;
    }
}
