package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** La définition n'a aucun brouillon à publier. */
public class AucunBrouillon extends RegleMetierViolee {

    public static final String CODE = "surveillance.definition.aucun-brouillon";

    public AucunBrouillon() {
        super(CODE);
    }
}
