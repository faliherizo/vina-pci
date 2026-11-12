package ca.vinaitsolution.pci.exposition.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Installation inconnue du tenant ou hors de la portée de lecture (CA-5). */
public class InstallationIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "exposition.installation.introuvable";

    public InstallationIntrouvable() {
        super(CODE);
    }
}
