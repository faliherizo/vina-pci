package ca.vinaitsolution.pci.soutien.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun billet de ce demandeur, ou de la file de la plateforme, ne porte cet identifiant. */
public class BilletIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "soutien.billet-introuvable";

    public BilletIntrouvable() {
        super(CODE);
    }
}
