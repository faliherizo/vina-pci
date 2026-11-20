package ca.vinaitsolution.pci.analytique.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Exercice financier absent du tenant (ST-16 b) : 404, comme un exercice d'un autre tenant. */
public class ExerciceIntrouvable extends RessourceIntrouvable {

    public ExerciceIntrouvable() {
        super("analytique.exercice.introuvable");
    }
}
