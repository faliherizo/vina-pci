package ca.vinaitsolution.pci.patient.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

public record ConsulterPatientRequete(LocataireId locataire, PatientId patient) {
}
