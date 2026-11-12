package ca.vinaitsolution.pci.exposition.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une exposition retirée ne se retire plus (règle 2, CA-2). */
public class ExpositionDejaRetiree extends RegleMetierViolee {

    public static final String CODE = "exposition.deja-retiree";

    public ExpositionDejaRetiree() {
        super(CODE);
    }
}
