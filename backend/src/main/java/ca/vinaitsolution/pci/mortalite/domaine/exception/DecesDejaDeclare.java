package ca.vinaitsolution.pci.mortalite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Le patient a déjà un décès actif ; une erreur se corrige par le retrait (H-2). */
public class DecesDejaDeclare extends ConflitMetier {

    public static final String CODE = "mortalite.deces-deja-declare";

    public DecesDejaDeclare() {
        super(CODE);
    }
}
