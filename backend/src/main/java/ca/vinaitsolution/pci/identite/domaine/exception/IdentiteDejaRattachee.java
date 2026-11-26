package ca.vinaitsolution.pci.identite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Cette identité externe a déjà un compte dans le tenant. */
public class IdentiteDejaRattachee extends ConflitMetier {

    public static final String CODE = "identite.externe.deja-rattachee";

    public IdentiteDejaRattachee() {
        super(CODE);
    }
}
