package ca.vinaitsolution.pci.exposition.doublure;

import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;

/** Le contrat des ports exécuté contre la doublure en mémoire. */
class ExpositionMemoireTest implements ExpositionRepositoryContrat {

    private final ExpositionMemoire memoire = new ExpositionMemoire();

    @Override
    public ExpositionRepository expositions() {
        return memoire;
    }

    @Override
    public ParametresExpositionRepository parametres() {
        return memoire;
    }

    @Override
    public ExpositionLecture lecture() {
        return memoire;
    }
}
