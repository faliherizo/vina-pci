package ca.vinaitsolution.pci.configuration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;

public record DefinirTableauDeBordCommande(LocataireId locataire, List<String> indicateurs, Acteur auteur) {
}
