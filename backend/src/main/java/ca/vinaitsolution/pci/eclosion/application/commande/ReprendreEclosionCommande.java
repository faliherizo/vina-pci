package ca.vinaitsolution.pci.eclosion.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionReprisVue;

/** Reprise d'une éclosion historique d'un système source dans le tenant (ST-50). */
public record ReprendreEclosionCommande(LocataireId locataire, EclosionReprisVue eclosion) {
}
