package ca.vinaitsolution.pci.precaution.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Le patient visé n'existe pas dans le tenant. */
public class PatientInconnu extends RessourceIntrouvable {

    public static final String CODE = "precaution.patient-introuvable";

    public PatientInconnu() {
        super(CODE);
    }
}
