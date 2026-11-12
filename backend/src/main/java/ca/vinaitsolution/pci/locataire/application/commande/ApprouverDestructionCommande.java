package ca.vinaitsolution.pci.locataire.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ApprouverDestructionCommande(LocataireId locataire, Acteur approbateur) {
}
