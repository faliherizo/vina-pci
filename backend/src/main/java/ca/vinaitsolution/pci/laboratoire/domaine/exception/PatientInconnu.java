package ca.vinaitsolution.pci.laboratoire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Patient inconnu du tenant, dont celui d'un autre tenant (écart E-10) : 404, sans rien révéler. */
public class PatientInconnu extends RessourceIntrouvable {

    public static final String CODE = "laboratoire.patient-introuvable";

    public PatientInconnu() {
        super(CODE);
    }
}
