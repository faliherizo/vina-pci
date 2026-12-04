package ca.vinaitsolution.pci.parcours.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceUniteVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourJourVue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Port publié aux autres modules (ST-36 b, ADR 0027) : unités de soins occupées par les séjours, d'après leurs mouvements effectifs,
 * pour ventiler un taux par unité sans qu'aucun autre module ne lise les tables du parcours.
 */
public interface OccupationUnites {

    /**
     * Unité occupée par chaque séjour au jour demandé : dernière admission ou dernier transfert effectif commencé au plus tard ce jour
     * (avant l'admission : unité d'admission) ; absents : séjour inconnu, d'un autre tenant, ou sans mouvement effectif.
     */
    Map<SejourJourVue, UUID> unites(LocataireId locataire, Set<SejourJourVue> demandes);

    /** Patients-jours de l'installation sur la période, par unité occupée ; une unité sans jour dans la période ne figure pas. */
    List<PresenceUniteVue> patientsJours(LocataireId locataire, PeriodePresenceVue periode);
}
