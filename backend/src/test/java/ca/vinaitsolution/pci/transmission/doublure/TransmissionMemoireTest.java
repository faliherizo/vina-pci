package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;

/** Le contrat exécuté contre la doublure en mémoire. */
class TransmissionMemoireTest implements TransmissionContrat {

    private final TransmissionMemoire memoire = new TransmissionMemoire();

    @Override
    public TransmissionRepository transmissions() {
        return memoire;
    }

    @Override
    public TransmissionLecture lecture() {
        return memoire;
    }

    @Override
    public DesignationRepository designations() {
        return memoire;
    }
}
