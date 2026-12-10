package ca.vinaitsolution.pci.identite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun rôle du tenant ne porte cet identifiant. */
public class RoleIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "identite.role.introuvable";

    public RoleIntrouvable() {
        super(CODE);
    }
}
