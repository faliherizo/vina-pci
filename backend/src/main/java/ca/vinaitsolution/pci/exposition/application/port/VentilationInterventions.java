package ca.vinaitsolution.pci.exposition.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.AttributionInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.exposition.application.vue.CompteInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.ValeurInterventionVue;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Port publié aux autres modules (ST-21, ADR 0033) : valeur de l'axe de l'intervention attribuée à chaque cas, et nombre d'interventions
 * par valeur, pour ventiler un taux d'infections de sites opératoires sans qu'aucun autre module ne lise les tables des expositions.
 */
public interface VentilationInterventions {

    /** Valeur de l'axe par cas attribué ; absents : cas sans intervention dans la fenêtre, ou intervention sans valeur pour l'axe. */
    Map<UUID, ValeurInterventionVue> attribuer(LocataireId locataire, AttributionInterventionsVue demande);

    /** Interventions du type commencées dans la période à l'installation, par valeur de l'axe ; sans valeur : non comptées. */
    List<CompteInterventionsVue> interventions(LocataireId locataire, AxeInterventionVue axe, PeriodeInterventionsVue periode);
}
