package ca.vinaitsolution.pci.referentiel.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Map;

public record CreerCatalogueCommande(LocataireId locataire, String code, Map<String, String> libelles) {
}
