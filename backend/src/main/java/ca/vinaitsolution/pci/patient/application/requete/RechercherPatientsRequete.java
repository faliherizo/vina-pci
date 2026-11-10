package ca.vinaitsolution.pci.patient.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.critere.CriteresRecherchePatients;

public record RechercherPatientsRequete(LocataireId locataire, CriteresRecherchePatients criteres) {
}
