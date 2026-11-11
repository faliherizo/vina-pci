package ca.vinaitsolution.pci.laboratoire.doublure;

import ca.vinaitsolution.pci.laboratoire.application.port.LaboratoireLecture;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ParametresLaboratoireRepository;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ResultatRepository;

class LaboratoireMemoireTest implements LaboratoireRepositoryContrat {

    private final LaboratoireMemoire memoire = new LaboratoireMemoire();

    @Override
    public ResultatRepository resultats() {
        return memoire;
    }

    @Override
    public ParametresLaboratoireRepository parametres() {
        return memoire;
    }

    @Override
    public LaboratoireLecture lecture() {
        return memoire;
    }
}
