package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Le code de définition est déjà pris dans le tenant. */
public class CodeDefinitionDejaUtilise extends ConflitMetier {

    public static final String CODE = "surveillance.definition.code-deja-utilise";

    public CodeDefinitionDejaUtilise() {
        super(CODE);
    }
}
