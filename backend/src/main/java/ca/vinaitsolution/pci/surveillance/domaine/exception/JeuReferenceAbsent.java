package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun jeu de définitions de référence n'est livré avec cette installation (ST-31). */
public class JeuReferenceAbsent extends RessourceIntrouvable {

    public static final String CODE = "surveillance.jeu-reference.absent";

    public JeuReferenceAbsent() {
        super(CODE);
    }
}
