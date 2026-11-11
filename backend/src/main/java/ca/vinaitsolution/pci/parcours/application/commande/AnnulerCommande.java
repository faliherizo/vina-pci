package ca.vinaitsolution.pci.parcours.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.AnnulationVue;

public record AnnulerCommande(LocataireId locataire, AnnulationVue annulation) {
}
