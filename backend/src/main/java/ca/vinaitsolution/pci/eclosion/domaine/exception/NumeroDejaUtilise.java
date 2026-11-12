package ca.vinaitsolution.pci.eclosion.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Le numéro est déjà celui d'une autre éclosion du tenant (CA-6). */
public class NumeroDejaUtilise extends ConflitMetier {

    public static final String CODE = "eclosion.numero.deja-utilise";

    public NumeroDejaUtilise() {
        super(CODE);
    }
}
