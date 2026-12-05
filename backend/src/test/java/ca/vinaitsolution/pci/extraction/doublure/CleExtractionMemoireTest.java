package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;

/** Le contrat des clés d'extraction exécuté contre la doublure en mémoire. */
class CleExtractionMemoireTest implements CleExtractionContrat {

    private final CleExtractionMemoire memoire = new CleExtractionMemoire();

    @Override
    public CleExtractionRepository depot() {
        return memoire;
    }

    @Override
    public ClesExtractionLecture lecture() {
        return memoire;
    }
}
