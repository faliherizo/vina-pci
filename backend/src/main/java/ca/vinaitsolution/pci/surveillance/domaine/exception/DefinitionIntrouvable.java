package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucune définition (ou version) de cet identifiant dans le tenant. */
public class DefinitionIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "surveillance.definition.introuvable";

    public DefinitionIntrouvable() {
        super(CODE);
    }
}
