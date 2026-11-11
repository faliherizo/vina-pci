package ca.vinaitsolution.pci.parcours.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.PassageVue;

public record PasserCommande(LocataireId locataire, PassageVue passage) {
}
