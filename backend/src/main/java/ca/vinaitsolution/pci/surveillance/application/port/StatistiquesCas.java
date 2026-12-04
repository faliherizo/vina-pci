package ca.vinaitsolution.pci.surveillance.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasResultatVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteInstallationVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Port publié aux autres modules (ST-08) : agrégats en base des cas (projections de lecture), jamais un chargement d'agrégats.
 * Les états retenus incluent les cas sans décision si l'état initial du workflow en fait partie.
 */
public interface StatistiquesCas {

    /** Nombre de cas du filtre aux états retenus (vide : tous les cas). */
    long compter(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats);

    /** Cas par jour de début (seulement les jours qui en comptent), période ≤ 366 jours. */
    List<CompteJourVue> parJour(LocataireId locataire, FiltreStatistiquesVue filtre);

    /** Cas par installation (hors cas sans installation), du plus grand nombre au plus petit. */
    List<CompteInstallationVue> parInstallation(LocataireId locataire, FiltreStatistiquesVue filtre);

    /**
     * Cas du filtre aux états retenus par séjour (ST-16 b) ; une ligne sans séjour regroupe les cas non rattachés. Au plus un
     * nombre de lignes égal au nombre de séjours distincts de la période, borné par l'appelant.
     */
    List<CompteSejourVue> parSejour(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats);

    /**
     * Cas du filtre aux états retenus par séjour et par jour de début (ST-36 b : unité occupée au jour du cas) ; une ligne sans séjour
     * regroupe les cas non rattachés de ce jour. Sans ordre garanti ; au plus un nombre de lignes égal au nombre de séjours distincts
     * de la période multiplié par le nombre de jours, borné par l'appelant.
     */
    List<CompteSejourJourVue> parSejourEtJour(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats);

    /**
     * Cas du filtre aux états retenus (vide : tous), par date de début, au plus {@code borne} (ST-21 : attribution des cas aux
     * interventions) ; mêmes états retenus que {@link #compter}.
     */
    List<CasListeVue> casRetenus(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats, int borne);

    /**
     * Cas du filtre aux états retenus (vide : tous) avec leur résultat déclencheur, au plus {@code borne} (ST-24 : ventilation par
     * pathogène) ; mêmes états retenus que {@link #compter}.
     */
    List<CasResultatVue> resultatsDeclencheurs(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats, int borne);

    /** Cas du filtre par date de début, au plus {@code borne}. */
    List<CasListeVue> liste(LocataireId locataire, FiltreStatistiquesVue filtre, int borne);

    /** Catalogue des programmes désigné par la surveillance (UUID textuel). */
    Optional<String> catalogueProgrammes(LocataireId locataire);

    /** Catalogue des états du workflow des cas désigné (UUID textuel). */
    Optional<String> catalogueEtats(LocataireId locataire);
}
