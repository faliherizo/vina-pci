package ca.vinaitsolution.pci.eclosion.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Le cas n'existe pas dans le tenant ou n'est pas dans la portée de l'utilisateur (CA-5). */
public class CasIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "eclosion.cas.introuvable";

    public CasIntrouvable() {
        super(CODE);
    }
}
