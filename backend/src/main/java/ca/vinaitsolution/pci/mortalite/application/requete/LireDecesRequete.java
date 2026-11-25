package ca.vinaitsolution.pci.mortalite.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

public record LireDecesRequete(LocataireId locataire, UUID patient) {
}
