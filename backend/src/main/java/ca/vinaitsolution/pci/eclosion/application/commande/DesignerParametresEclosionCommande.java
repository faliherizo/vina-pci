package ca.vinaitsolution.pci.eclosion.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.CataloguesEclosionVue;

public record DesignerParametresEclosionCommande(LocataireId locataire, CataloguesEclosionVue catalogues) {
}
