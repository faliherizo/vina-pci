package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;

/** Le contrat des cas des patients exécuté contre la doublure en mémoire. */
class DiagnosticsPatientsMemoireTest implements DiagnosticsPatientsContrat {

    private final SurveillanceMemoire memoire = new SurveillanceMemoire();

    @Override
    public CasRepository cas() {
        return memoire;
    }

    @Override
    public DiagnosticsPatients diagnostics() {
        return new DiagnosticsPatientsMemoire(memoire);
    }
}
