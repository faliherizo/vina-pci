package ca.vinaitsolution.pci.mortalite.doublure;

import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;

/** Le contrat des décès exécuté contre la doublure en mémoire. */
class DecesMemoireTest implements DecesContrat {

    private final DecesMemoire memoire = new DecesMemoire();

    @Override
    public DecesRepository depot() {
        return memoire;
    }

    @Override
    public RegistreDeces registre() {
        return memoire;
    }
}
