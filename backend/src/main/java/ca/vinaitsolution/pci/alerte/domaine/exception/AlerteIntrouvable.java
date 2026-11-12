package ca.vinaitsolution.pci.alerte.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucune alerte de cet identifiant dans le tenant, ou hors de la portée de l'utilisateur. */
public class AlerteIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "alerte.introuvable";

    public AlerteIntrouvable() {
        super(CODE);
    }
}
