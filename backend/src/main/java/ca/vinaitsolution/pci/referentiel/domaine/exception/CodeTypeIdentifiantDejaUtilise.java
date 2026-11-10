package ca.vinaitsolution.pci.referentiel.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

public class CodeTypeIdentifiantDejaUtilise extends ConflitMetier {

    public static final String CODE = "referentiel.type-identifiant.code-deja-utilise";

    public CodeTypeIdentifiantDejaUtilise() {
        super(CODE);
    }
}
