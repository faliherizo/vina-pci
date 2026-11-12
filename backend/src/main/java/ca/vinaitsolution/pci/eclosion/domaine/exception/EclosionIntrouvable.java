package ca.vinaitsolution.pci.eclosion.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucune éclosion de cet identifiant dans le tenant, ou hors de la portée de l'utilisateur. */
public class EclosionIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "eclosion.introuvable";

    public EclosionIntrouvable() {
        super(CODE);
    }
}
