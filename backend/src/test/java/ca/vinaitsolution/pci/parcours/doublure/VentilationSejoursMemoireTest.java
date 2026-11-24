package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;

/** Le contrat de la ventilation des séjours exécuté contre la doublure en mémoire. */
class VentilationSejoursMemoireTest implements VentilationSejoursContrat {

    private final SejourRepositoryMemoire memoire = new SejourRepositoryMemoire();

    @Override
    public SejourRepository sejours() {
        return memoire;
    }

    @Override
    public VentilationSejours ventilation() {
        return new VentilationSejoursMemoire(memoire);
    }
}
