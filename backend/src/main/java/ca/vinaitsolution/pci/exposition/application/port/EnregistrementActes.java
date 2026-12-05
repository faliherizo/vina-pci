package ca.vinaitsolution.pci.exposition.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.ActesRecusVue;

/**
 * Port publié aux autres modules (ST-46) : des actes reçus d'un système source deviennent des expositions. Le module traduit chaque
 * code par la correspondance du tenant vers son catalogue des types d'exposition ; un acte sans correspondance, futur ou déjà reçu
 * est sans effet — jamais d'erreur métier. Rend le nombre d'expositions créées.
 */
public interface EnregistrementActes {

    int enregistrer(LocataireId locataire, ActesRecusVue actes);
}
