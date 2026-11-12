package ca.vinaitsolution.pci.retention.doublure;

import ca.vinaitsolution.pci.retention.application.port.PurgeLecture;
import ca.vinaitsolution.pci.retention.domaine.port.RegistrePurgesRepository;

/** Le contrat exécuté contre la doublure en mémoire. */
class RegistrePurgesMemoireTest implements RegistrePurgesContrat {

    private final RegistrePurgesMemoire memoire = new RegistrePurgesMemoire();

    @Override
    public RegistrePurgesRepository registre() {
        return memoire;
    }

    @Override
    public PurgeLecture lecture() {
        return memoire;
    }
}
