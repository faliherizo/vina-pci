package ca.vinaitsolution.pci.analytique.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Le code est déjà celui d'un autre indicateur du tenant (règle 5). */
public class CodeDejaUtilise extends ConflitMetier {

    public static final String CODE = "analytique.indicateur.code-deja-utilise";

    public CodeDejaUtilise() {
        super(CODE);
    }
}
