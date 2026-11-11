package ca.vinaitsolution.pci.laboratoire.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatRecuVue;

public record RecevoirResultatCommande(LocataireId locataire, ResultatRecuVue resultat) {
}
