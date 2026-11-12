package ca.vinaitsolution.pci.exposition.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucune exposition de cet identifiant pour ce patient du tenant, ou hors de la portée de gestion. */
public class ExpositionIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "exposition.introuvable";

    public ExpositionIntrouvable() {
        super(CODE);
    }
}
