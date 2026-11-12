package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;

class SurveillanceMemoireTest implements SurveillanceRepositoryContrat {

    private final SurveillanceMemoire memoire = new SurveillanceMemoire();

    @Override
    public DefinitionRepository definitions() {
        return memoire;
    }

    @Override
    public ParametresSurveillanceRepository parametres() {
        return memoire;
    }

    @Override
    public CasRepository cas() {
        return memoire;
    }
}
