package ca.vinaitsolution.pci.alerte.application.commande;

import ca.vinaitsolution.pci.alerte.application.vue.PortageReprisVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Reprise d'un portage d'un système source dans le tenant (ST-47). */
public record ReprendrePortageCommande(LocataireId locataire, PortageReprisVue portage) {
}
