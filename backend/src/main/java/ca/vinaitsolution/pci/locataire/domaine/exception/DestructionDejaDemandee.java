package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une seule demande de destruction par tenant. */
public class DestructionDejaDemandee extends RegleMetierViolee {

    public static final String CODE = "locataire.destruction-deja-demandee";

    public DestructionDejaDemandee() {
        super(CODE);
    }
}
