package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucune taxe ne porte cet identifiant. */
public class TaxeIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "locataire.taxe.introuvable";

    public TaxeIntrouvable() {
        super(CODE);
    }
}
