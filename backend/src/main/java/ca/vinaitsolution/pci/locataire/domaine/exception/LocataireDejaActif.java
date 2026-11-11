package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Seul un tenant suspendu peut être réactivé. */
public class LocataireDejaActif extends RegleMetierViolee {

    public static final String CODE = "locataire.deja-actif";

    public LocataireDejaActif() {
        super(CODE);
    }
}
