package ca.vinaitsolution.pci.precaution.doublure;

import ca.vinaitsolution.pci.precaution.application.port.StatutPrecautions;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;

/** Le contrat du statut « sous précautions » (ST-51) exécuté sur la doublure en mémoire. */
class StatutPrecautionsMemoireTest implements StatutPrecautionsContrat {

    private final PrecautionMemoire memoire = new PrecautionMemoire();

    @Override
    public PrecautionRepository precautions() {
        return memoire;
    }

    @Override
    public StatutPrecautions statut() {
        return memoire;
    }
}
