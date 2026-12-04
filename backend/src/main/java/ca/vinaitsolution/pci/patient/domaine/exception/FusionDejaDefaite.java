package ca.vinaitsolution.pci.patient.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Une fusion ne se défait qu'une fois. */
public class FusionDejaDefaite extends ConflitMetier {

    public static final String CODE = "patient.fusion.deja-defaite";

    public FusionDejaDefaite() {
        super(CODE);
    }
}
