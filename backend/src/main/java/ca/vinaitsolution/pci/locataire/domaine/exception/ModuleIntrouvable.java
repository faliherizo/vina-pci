package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun module de la plateforme ne porte ce code (ST-65, CA-3). */
public class ModuleIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "locataire.module-introuvable";

    public ModuleIntrouvable() {
        super(CODE);
    }
}
