package ca.vinaitsolution.pci.analytique.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Installation hors de la portée de lecture de l'utilisateur. */
public class InstallationIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "analytique.installation.introuvable";

    public InstallationIntrouvable() {
        super(CODE);
    }
}
