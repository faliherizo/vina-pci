package ca.vinaitsolution.pci.patient.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Objects;

/** Fusions d'un patient (fiche, ST-38). */
public record ListerFusionsPatientRequete(LocataireId locataire, PatientId patient) {

    public ListerFusionsPatientRequete {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(patient, "patient");
    }
}
