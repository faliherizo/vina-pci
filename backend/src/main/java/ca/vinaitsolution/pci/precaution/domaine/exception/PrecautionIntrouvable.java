package ca.vinaitsolution.pci.precaution.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucune précaution de cet identifiant pour ce patient dans le tenant, ou hors de la portée de l'utilisateur. */
public class PrecautionIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "precaution.introuvable";

    public PrecautionIntrouvable() {
        super(CODE);
    }
}
