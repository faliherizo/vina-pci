package ca.vinaitsolution.pci.configuration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

public record PublierFormulaireCommande(LocataireId locataire, UUID formulaire, Acteur approbateur) {
}
