package ca.vinaitsolution.pci.transmission.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;

/** État déclencheur (vide : aucun) et programmes déclarables, identifiants de valeurs de catalogue. */
public record DefinirDesignationCommande(LocataireId locataire, String etatDeclencheur, List<String> programmes) {
}
