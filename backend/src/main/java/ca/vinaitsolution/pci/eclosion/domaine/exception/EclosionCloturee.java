package ca.vinaitsolution.pci.eclosion.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une éclosion clôturée ne se modifie plus (règle 3). */
public class EclosionCloturee extends RegleMetierViolee {

    public static final String CODE = "eclosion.cloturee";

    public EclosionCloturee() {
        super(CODE);
    }
}
