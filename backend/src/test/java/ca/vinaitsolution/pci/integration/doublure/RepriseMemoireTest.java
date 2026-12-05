package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.integration.application.port.RepriseLecture;
import ca.vinaitsolution.pci.integration.domaine.port.RepriseRepository;

/** Contrat des rapports de reprise contre la doublure. */
class RepriseMemoireTest implements RepriseContrat {

    private final RepriseMemoire memoire = new RepriseMemoire();

    @Override
    public RepriseRepository reprises() {
        return memoire;
    }

    @Override
    public RepriseLecture lecture() {
        return memoire;
    }
}
