package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Code de connecteur déjà pris dans le tenant. */
public class CodeConnecteurDejaUtilise extends ConflitMetier {

    public static final String CODE = "integration.connecteur.code-deja-utilise";

    public CodeConnecteurDejaUtilise() {
        super(CODE);
    }
}
