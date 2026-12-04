package ca.vinaitsolution.pci.notification.doublure;

import ca.vinaitsolution.pci.notification.application.port.AvisLecture;
import ca.vinaitsolution.pci.notification.domaine.port.AvisRepository;
import ca.vinaitsolution.pci.notification.domaine.port.LecturesAvisRepository;

/** La doublure des avis respecte le contrat des adaptateurs (ST-32). */
class AvisMemoireTest implements AvisContrat {

    private final AvisMemoire memoire = new AvisMemoire();

    @Override
    public AvisRepository avis() {
        return memoire;
    }

    @Override
    public LecturesAvisRepository lectures() {
        return memoire;
    }

    @Override
    public AvisLecture lecture() {
        return memoire;
    }
}
