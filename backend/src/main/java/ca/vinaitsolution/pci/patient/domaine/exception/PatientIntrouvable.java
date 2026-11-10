package ca.vinaitsolution.pci.patient.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Patient absent ou d'un autre tenant : même réponse 404 (on ne confirme pas l'existence). */
public class PatientIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "patient.introuvable";

    public PatientIntrouvable() {
        super(CODE);
    }
}
