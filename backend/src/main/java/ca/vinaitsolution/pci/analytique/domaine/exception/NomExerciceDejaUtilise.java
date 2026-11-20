package ca.vinaitsolution.pci.analytique.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Deux enregistrements simultanés d'un exercice du même nom : le second répond 409 (ST-16 b). */
public class NomExerciceDejaUtilise extends ConflitMetier {

    public NomExerciceDejaUtilise() {
        super("analytique.exercice.nom-deja-utilise");
    }
}
