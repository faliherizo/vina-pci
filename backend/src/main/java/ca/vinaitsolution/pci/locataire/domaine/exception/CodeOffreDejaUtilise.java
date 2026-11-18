package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Code d'offre déjà présent au catalogue. */
public class CodeOffreDejaUtilise extends ConflitMetier {

    public static final String CODE = "locataire.offre.code-deja-utilise";

    public CodeOffreDejaUtilise() {
        super(CODE);
    }
}
