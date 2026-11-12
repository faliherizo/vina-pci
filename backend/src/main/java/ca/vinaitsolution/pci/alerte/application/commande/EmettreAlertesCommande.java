package ca.vinaitsolution.pci.alerte.application.commande;

import ca.vinaitsolution.pci.alerte.application.vue.MouvementVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record EmettreAlertesCommande(LocataireId locataire, MouvementVue mouvement) {
}
