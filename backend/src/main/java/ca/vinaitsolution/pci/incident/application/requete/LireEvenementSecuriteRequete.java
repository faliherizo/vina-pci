package ca.vinaitsolution.pci.incident.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record LireEvenementSecuriteRequete(LocataireId locataire, String evenement) {
}
