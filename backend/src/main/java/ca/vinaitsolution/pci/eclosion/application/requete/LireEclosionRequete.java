package ca.vinaitsolution.pci.eclosion.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

public record LireEclosionRequete(LocataireId locataire, UUID eclosion) {
}
