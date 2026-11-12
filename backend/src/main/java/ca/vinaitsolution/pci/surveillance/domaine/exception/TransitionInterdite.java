package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Le workflow du tenant ne prévoit pas cette transition depuis l'état courant du cas (CA-2). */
public class TransitionInterdite extends RegleMetierViolee {

    public static final String CODE = "surveillance.cas.transition-interdite";

    public TransitionInterdite() {
        super(CODE);
    }
}
