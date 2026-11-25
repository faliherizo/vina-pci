package ca.vinaitsolution.pci.identite.application.requete;

import ca.vinaitsolution.pci.commun.application.vue.IdentiteExterneVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ResoudreRattachementRequete(LocataireId locataire, IdentiteExterneVue identite) {
}
