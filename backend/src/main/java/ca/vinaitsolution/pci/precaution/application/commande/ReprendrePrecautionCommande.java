package ca.vinaitsolution.pci.precaution.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;

/** Reprise d'une précaution d'un système source dans le tenant (ST-48). */
public record ReprendrePrecautionCommande(LocataireId locataire, PrecautionReprisVue precaution) {
}
