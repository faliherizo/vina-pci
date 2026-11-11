package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun connecteur du tenant ne porte ce code ou cet identifiant. */
public class ConnecteurIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "integration.connecteur.introuvable";

    public ConnecteurIntrouvable() {
        super(CODE);
    }
}
