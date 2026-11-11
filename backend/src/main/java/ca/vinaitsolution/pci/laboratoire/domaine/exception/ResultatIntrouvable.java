package ca.vinaitsolution.pci.laboratoire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Correction reçue pour un résultat que la plateforme ne connaît pas. */
public class ResultatIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "laboratoire.resultat.introuvable";

    public ResultatIntrouvable() {
        super(CODE);
    }
}
