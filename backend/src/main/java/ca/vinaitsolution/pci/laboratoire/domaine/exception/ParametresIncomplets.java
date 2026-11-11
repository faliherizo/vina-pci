package ca.vinaitsolution.pci.laboratoire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Le tenant n'a pas désigné le catalogue nécessaire à la traduction du résultat. */
public class ParametresIncomplets extends RegleMetierViolee {

    public static final String CODE = "laboratoire.parametres.incomplets";

    public ParametresIncomplets() {
        super(CODE);
    }
}
