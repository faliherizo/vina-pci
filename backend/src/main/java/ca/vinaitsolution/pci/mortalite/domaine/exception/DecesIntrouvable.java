package ca.vinaitsolution.pci.mortalite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun décès de cet identifiant pour ce patient du tenant, ou hors de la portée de l'utilisateur. */
public class DecesIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "mortalite.deces-introuvable";

    public DecesIntrouvable() {
        super(CODE);
    }
}
