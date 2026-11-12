package ca.vinaitsolution.pci.eclosion.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une éclosion regroupe au plus {@code Eclosion.MAXIMUM_CAS} cas : sa fiche reste une lecture bornée. */
public class CasTropNombreux extends RegleMetierViolee {

    public static final String CODE = "eclosion.cas.trop-nombreux";

    public CasTropNombreux() {
        super(CODE);
    }
}
