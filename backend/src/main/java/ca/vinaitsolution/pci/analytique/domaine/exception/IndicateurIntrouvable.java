package ca.vinaitsolution.pci.analytique.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun indicateur de cet identifiant dans le tenant. */
public class IndicateurIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "analytique.indicateur.introuvable";

    public IndicateurIntrouvable() {
        super(CODE);
    }
}
