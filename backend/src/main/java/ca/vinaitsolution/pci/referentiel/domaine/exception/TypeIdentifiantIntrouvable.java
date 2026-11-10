package ca.vinaitsolution.pci.referentiel.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

public class TypeIdentifiantIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "referentiel.type-identifiant.introuvable";

    public TypeIdentifiantIntrouvable() {
        super(CODE);
    }
}
