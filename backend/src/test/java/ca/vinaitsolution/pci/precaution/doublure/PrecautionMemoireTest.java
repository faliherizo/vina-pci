package ca.vinaitsolution.pci.precaution.doublure;

import ca.vinaitsolution.pci.precaution.application.port.PrecautionLecture;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;

class PrecautionMemoireTest implements PrecautionRepositoryContrat {

    private final PrecautionMemoire memoire = new PrecautionMemoire();

    @Override
    public PrecautionRepository precautions() {
        return memoire;
    }

    @Override
    public ParametresPrecautionRepository parametres() {
        return memoire;
    }

    @Override
    public PrecautionLecture lecture() {
        return memoire;
    }
}
