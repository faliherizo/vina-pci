package ca.vinaitsolution.pci.evenement.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.application.critere.CriteresRapportEvenements;
import ca.vinaitsolution.pci.evenement.application.vue.CompteValeurVue;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementRapporteVue;

import java.util.List;

/** Mesure des événements d'un formulaire (ST-19, comme VentilationSejours : agrégats et détail paginé). */
public interface MesureEvenements {

    /** Valeurs distinctes du champ au plus dans la répartition ; au-delà, les valeurs les moins fréquentes n'y figurent pas (le total et le
     *  détail les comptent toujours). */
    int VALEURS_MAXIMALES = 200;

    /** Nombre d'événements par valeur du champ, du plus fréquent au moins fréquent, au plus {@link #VALEURS_MAXIMALES} valeurs. */
    List<CompteValeurVue> repartition(LocataireId locataire, CriteresRapportEvenements criteres);

    /** Détail des événements, du plus récent au plus ancien ; son total est le nombre d'événements du rapport. */
    Page<EvenementRapporteVue> detail(LocataireId locataire, CriteresRapportEvenements criteres);
}
