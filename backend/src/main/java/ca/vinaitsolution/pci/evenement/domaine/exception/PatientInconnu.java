package ca.vinaitsolution.pci.evenement.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun patient de cet identifiant dans le tenant. */
public class PatientInconnu extends RessourceIntrouvable {

    public static final String CODE = "evenement.patient.introuvable";

    public PatientInconnu() {
        super(CODE);
    }
}
