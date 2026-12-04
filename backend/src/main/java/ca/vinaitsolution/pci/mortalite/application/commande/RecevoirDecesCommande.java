package ca.vinaitsolution.pci.mortalite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesSignaleVue;

/** Décès signalé par l'ADT pour ce tenant (ST-34). */
public record RecevoirDecesCommande(LocataireId locataire, DecesSignaleVue signale) {
}
