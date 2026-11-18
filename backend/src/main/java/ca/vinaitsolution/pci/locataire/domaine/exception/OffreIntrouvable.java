package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucune offre du catalogue ne porte cet identifiant. */
public class OffreIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "locataire.offre.introuvable";

    public OffreIntrouvable() {
        super(CODE);
    }
}
