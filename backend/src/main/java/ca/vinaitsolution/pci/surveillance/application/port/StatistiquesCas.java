package ca.vinaitsolution.pci.surveillance.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteInstallationVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteJourVue;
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

    /** Cas du filtre par date de début, au plus {@code borne}. */
    List<CasListeVue> liste(LocataireId locataire, FiltreStatistiquesVue filtre, int borne);

    /** Catalogue des programmes désigné par la surveillance (UUID textuel). */
    Optional<String> catalogueProgrammes(LocataireId locataire);

    /** Catalogue des états du workflow des cas désigné (UUID textuel). */
    Optional<String> catalogueEtats(LocataireId locataire);
}
