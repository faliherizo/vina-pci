package ca.vinaitsolution.pci.alerte.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun portage de cet identifiant pour ce patient du tenant. */
public class PortageIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "alerte.portage.introuvable";

    public PortageIntrouvable() {
        super(CODE);
    }
}
