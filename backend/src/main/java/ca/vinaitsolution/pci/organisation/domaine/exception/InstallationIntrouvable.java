package ca.vinaitsolution.pci.organisation.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

public class InstallationIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "organisation.installation.introuvable";

    public InstallationIntrouvable() {
        super(CODE);
    }
}
