package ca.vinaitsolution.pci.identite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Le tenant n'a pas de fournisseur d'identité actif. */
public class FournisseurNonConfigure extends RegleMetierViolee {

    public static final String CODE = "identite.externe.fournisseur-absent";

    public FournisseurNonConfigure() {
        super(CODE);
    }
}
