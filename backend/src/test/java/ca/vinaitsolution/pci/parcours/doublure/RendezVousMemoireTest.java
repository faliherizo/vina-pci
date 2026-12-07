package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.parcours.application.port.RendezVousLecture;
import ca.vinaitsolution.pci.parcours.domaine.port.RendezVousRepository;

/** Le contrat des rendez-vous (ST-51) exécuté sur la doublure en mémoire. */
class RendezVousMemoireTest implements RendezVousRepositoryContrat {

    private final RendezVousMemoire memoire = new RendezVousMemoire();

    @Override
    public RendezVousRepository rendezVous() {
        return memoire;
    }

    @Override
    public RendezVousLecture lecture() {
        return memoire;
    }
}
