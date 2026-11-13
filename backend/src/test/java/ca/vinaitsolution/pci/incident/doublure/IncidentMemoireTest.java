package ca.vinaitsolution.pci.incident.doublure;

import ca.vinaitsolution.pci.incident.application.port.EvenementSecuriteLecture;
import ca.vinaitsolution.pci.incident.domaine.port.EvenementSecuriteRepository;
import ca.vinaitsolution.pci.incident.domaine.port.SeuilsDetectionRepository;

/** Le contrat exécuté contre les doublures en mémoire. */
class IncidentMemoireTest implements IncidentRegistresContrat {

    private final EvenementSecuriteMemoire memoire = new EvenementSecuriteMemoire();
    private final SeuilsDetectionMemoire seuils = new SeuilsDetectionMemoire();

    @Override
    public EvenementSecuriteRepository evenements() {
        return memoire;
    }

    @Override
    public EvenementSecuriteLecture lecture() {
        return memoire;
    }

    @Override
    public SeuilsDetectionRepository seuils() {
        return seuils;
    }
}
