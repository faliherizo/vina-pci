package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun cas de cet identifiant dans le tenant, ou hors de la portée de l'utilisateur. */
public class CasIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "surveillance.cas.introuvable";

    public CasIntrouvable() {
        super(CODE);
    }
}
