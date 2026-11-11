package ca.vinaitsolution.pci.referentiel.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une valeur retirée ne se retire pas une seconde fois. */
public class ValeurRetiree extends RegleMetierViolee {

    public static final String CODE = "referentiel.valeur.retiree";

    public ValeurRetiree() {
        super(CODE);
    }
}
