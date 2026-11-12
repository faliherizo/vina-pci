package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** On ne détruit qu'un tenant suspendu. */
public class LocataireNonSuspendu extends RegleMetierViolee {

    public static final String CODE = "locataire.non-suspendu";

    public LocataireNonSuspendu() {
        super(CODE);
    }
}
