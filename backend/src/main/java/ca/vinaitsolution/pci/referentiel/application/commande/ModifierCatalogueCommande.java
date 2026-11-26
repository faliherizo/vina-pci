package ca.vinaitsolution.pci.referentiel.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;

import java.util.Map;

public record ModifierCatalogueCommande(LocataireId locataire, CatalogueId catalogue, Map<String, String> libelles) {
}
