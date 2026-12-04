package ca.vinaitsolution.pci.notification.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Avis absent, d'un autre tenant ou d'un type que le lecteur ne peut pas voir : même réponse 404 (ST-32, R-4). */
public class AvisIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "notification.avis.introuvable";

    public AvisIntrouvable() {
        super(CODE);
    }
}
