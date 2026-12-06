package ca.vinaitsolution.pci.eclosion.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionReprisVue;
import ca.vinaitsolution.pci.eclosion.application.vue.IssueRepriseEclosionVue;

/**
 * Port publié aux autres modules (ST-50, ADR 0050) : reprise d'une éclosion historique d'un système source. Chaque appel est une
 * transaction ; il ne publie aucun événement et ne rattache aucun cas. Un refus métier (installation inconnue ou fermée pendant
 * l'éclosion, code sans correspondance, date future, numéro invalide ou déjà pris) est levé en {@code ExceptionMetier} à code stable.
 */
public interface RepriseDEclosions {

    IssueRepriseEclosionVue reprendre(LocataireId locataire, EclosionReprisVue eclosion);
}
