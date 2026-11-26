package ca.vinaitsolution.pci.referentiel.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.ValeurCatalogueId;

public record ReactiverValeurCatalogueCommande(LocataireId locataire, CatalogueId catalogue, ValeurCatalogueId valeur) {
}
