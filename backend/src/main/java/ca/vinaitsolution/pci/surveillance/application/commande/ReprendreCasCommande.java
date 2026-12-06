package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasReprisVue;

/** Reprise d'un cas historique d'un système source dans le tenant (ST-49). */
public record ReprendreCasCommande(LocataireId locataire, CasReprisVue cas) {
}
