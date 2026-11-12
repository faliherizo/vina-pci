package ca.vinaitsolution.pci.eclosion.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Un cas n'est rattaché qu'une fois à une même éclosion (règle 2). */
public class CasDejaRattache extends RegleMetierViolee {

    public static final String CODE = "eclosion.cas.deja-rattache";

    public CasDejaRattache() {
        super(CODE);
    }
}
