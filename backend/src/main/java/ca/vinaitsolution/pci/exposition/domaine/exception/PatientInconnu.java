package ca.vinaitsolution.pci.exposition.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun patient de cet identifiant dans le tenant. */
public class PatientInconnu extends RessourceIntrouvable {

    public static final String CODE = "exposition.patient.introuvable";

    public PatientInconnu() {
        super(CODE);
    }
}
