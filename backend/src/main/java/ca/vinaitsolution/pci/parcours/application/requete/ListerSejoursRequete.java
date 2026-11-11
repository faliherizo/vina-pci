package ca.vinaitsolution.pci.parcours.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;

public record ListerSejoursRequete(LocataireId locataire, PatientRef patient) {
}
