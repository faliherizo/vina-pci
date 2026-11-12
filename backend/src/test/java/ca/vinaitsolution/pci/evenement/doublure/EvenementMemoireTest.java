package ca.vinaitsolution.pci.evenement.doublure;

import ca.vinaitsolution.pci.evenement.application.port.EvenementLecture;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;

/** Le contrat exécuté contre la doublure en mémoire. */
class EvenementMemoireTest implements EvenementRepositoryContrat {

    private final EvenementMemoire memoire = new EvenementMemoire();

    @Override
    public EvenementRepository evenements() {
        return memoire;
    }

    @Override
    public EvenementLecture lecture() {
        return memoire;
    }
}
