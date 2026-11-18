package ca.vinaitsolution.pci.locataire.application.commande;

import ca.vinaitsolution.pci.locataire.application.commande.CreerTaxeCommande.ContenuTaxe;
import ca.vinaitsolution.pci.locataire.domaine.valeur.TaxeId;

/** Modification d'une taxe ; son code ne change pas. */
public record ModifierTaxeCommande(TaxeId taxe, ContenuTaxe contenu) {
}
