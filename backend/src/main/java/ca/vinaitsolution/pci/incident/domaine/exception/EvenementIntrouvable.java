package ca.vinaitsolution.pci.incident.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Événement de sécurité introuvable dans le tenant. */
public class EvenementIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "incident.evenement-introuvable";

    public EvenementIntrouvable() {
        super(CODE);
    }
}
