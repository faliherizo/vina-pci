package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucune reprise du tenant ne porte cet identifiant (ST-47). */
public class RepriseIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "integration.reprise.introuvable";

    public RepriseIntrouvable() {
        super(CODE);
    }
}
