package ca.vinaitsolution.pci.mortalite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Installation demandée au rapport hors de la portée de lecture de l'utilisateur. */
public class InstallationIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "mortalite.installation-introuvable";

    public InstallationIntrouvable() {
        super(CODE);
    }
}
