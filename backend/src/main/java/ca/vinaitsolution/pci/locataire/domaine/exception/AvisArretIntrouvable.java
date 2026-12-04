package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun avis d'arrêt ne porte cet identifiant. */
public class AvisArretIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "locataire.arret.introuvable";

    public AvisArretIntrouvable() {
        super(CODE);
    }
}
