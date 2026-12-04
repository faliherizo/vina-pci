package ca.vinaitsolution.pci.patient.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Fusion absente ou d'un autre tenant : même réponse 404. */
public class FusionIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "patient.fusion.introuvable";

    public FusionIntrouvable() {
        super(CODE);
    }
}
