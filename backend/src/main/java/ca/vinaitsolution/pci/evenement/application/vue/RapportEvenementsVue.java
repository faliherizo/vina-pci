package ca.vinaitsolution.pci.evenement.application.vue;

import ca.vinaitsolution.pci.commun.application.pagination.Page;

import java.util.List;

/**
 * Rapport des événements d'un formulaire (ST-19, A.4.12) : total (dénombrement complet), répartition par valeur du champ (du plus
 * fréquent au moins fréquent, au plus MesureEvenements.VALEURS_MAXIMALES valeurs) et page du détail.
 */
public record RapportEvenementsVue(long total, List<CompteValeurVue> repartition, Page<EvenementRapporteVue> detail) {

    public RapportEvenementsVue {
        repartition = List.copyOf(repartition);
    }
}
