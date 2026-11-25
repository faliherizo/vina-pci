package ca.vinaitsolution.pci.mortalite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

public record RetirerDecesCommande(LocataireId locataire, UUID patient, UUID deces, Acteur auteur) {
}
