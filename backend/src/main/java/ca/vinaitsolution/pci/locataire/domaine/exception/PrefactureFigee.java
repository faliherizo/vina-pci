package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Une préfacture validée est figée (MT-10 c, règle 4). */
public class PrefactureFigee extends ConflitMetier {

    public static final String CODE = "locataire.prefacture.deja-validee";

    public PrefactureFigee() {
        super(CODE);
    }
}
