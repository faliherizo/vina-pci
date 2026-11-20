package ca.vinaitsolution.pci.configuration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun complément d'aide pour cet écran du tenant (404). */
public class ComplementAideIntrouvable extends RessourceIntrouvable {

    public ComplementAideIntrouvable() {
        super("configuration.aide.introuvable");
    }
}
