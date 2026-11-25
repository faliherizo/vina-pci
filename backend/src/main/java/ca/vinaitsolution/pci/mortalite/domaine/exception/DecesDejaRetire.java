package ca.vinaitsolution.pci.mortalite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Un décès retiré ne se retire plus (règle 2). */
public class DecesDejaRetire extends RegleMetierViolee {

    public static final String CODE = "mortalite.deces-deja-retire";

    public DecesDejaRetire() {
        super(CODE);
    }
}
