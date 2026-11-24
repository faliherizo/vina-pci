package ca.vinaitsolution.pci.exposition.doublure;

import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;

/** Le contrat de la ventilation par intervention exécuté contre la doublure en mémoire. */
class VentilationInterventionsMemoireTest implements VentilationInterventionsContrat {

    private final ExpositionMemoire memoire = new ExpositionMemoire();

    @Override
    public ExpositionRepository expositions() {
        return memoire;
    }

    @Override
    public VentilationInterventions ventilation() {
        return new VentilationInterventionsMemoire(memoire);
    }
}
