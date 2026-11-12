package ca.vinaitsolution.pci.surveillance.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

public record LireCasRequete(LocataireId locataire, UUID cas) {
}
