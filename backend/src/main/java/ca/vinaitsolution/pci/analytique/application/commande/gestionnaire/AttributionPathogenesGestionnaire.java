package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.vue.IndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.service.VentilationTaux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.LigneVentilee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.port.CataloguesLaboratoire;
import ca.vinaitsolution.pci.laboratoire.application.port.HistoriqueResultats;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasResultatVue;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Attribue les cas d'une installation aux organismes du résultat qui les a déclenchés (ST-24, H-1 à H-4) : cas retenus et résultat
 * (surveillance), organismes (laboratoire), libellés (catalogue des organismes désigné). Un cas compte sous chacun de ses organismes ;
 * un cas déclaré ou sans organisme est « non attribué » ; chaque ligne porte le dénominateur du taux global.
 */
public class AttributionPathogenesGestionnaire {

    private final StatistiquesCas statistiques;
    private final HistoriqueResultats resultats;
    private final CataloguesLaboratoire catalogues;
    private final ValeursCatalogue valeurs;

    public AttributionPathogenesGestionnaire(StatistiquesCas statistiques, HistoriqueResultats resultats, CataloguesLaboratoire catalogues,
                                             ValeursCatalogue valeurs) {
        this.statistiques = statistiques;
        this.resultats = resultats;
        this.catalogues = catalogues;
        this.valeurs = valeurs;
    }

    public AttributionCasGestionnaire.Ventilation ventiler(LocataireId locataire, IndicateurVue.FormuleVue formule, PeriodePresenceVue periode,
                                                         long denominateur) {
        List<CasResultatVue> cas = statistiques.resultatsDeclencheurs(locataire, new FiltreStatistiquesVue(formule.programmeId(),
                Optional.of(Set.of(periode.installationId())), periode.debut(), periode.fin()), new HashSet<>(formule.etats()),
                AttributionInterventionsGestionnaire.CAS_MAXIMAUX + 1);
        if (cas.size() > AttributionInterventionsGestionnaire.CAS_MAXIMAUX) {
            throw new VentilationImpossible(VentilationImpossible.TROP_DE_CAS);
        }
        Map<UUID, List<UUID>> organismes = resultats.organismes(locataire, cas.stream().flatMap(ligne -> ligne.resultatId().stream())
                .collect(Collectors.toSet()));
        Map<String, Long> numerateurs = new HashMap<>();
        long nonAttribues = 0;
        for (CasResultatVue ligne : cas) {
            Set<UUID> agents = Set.copyOf(ligne.resultatId().map(organismes::get).orElse(List.of()));
            if (agents.isEmpty()) {
                nonAttribues++;
            }
            agents.forEach(agent -> numerateurs.merge(agent.toString(), 1L, Long::sum));
        }
        Map<String, Long> denominateurs = numerateurs.keySet().stream().collect(Collectors.toMap(Function.identity(), cle -> denominateur));
        Map<String, ValeurCatalogueVue> libelles = libelles(locataire);
        return new AttributionCasGestionnaire.Ventilation(VentilationTaux.ventiler(numerateurs, denominateurs, formule.multiplicateur()).stream()
                .map(ligne -> ligne(ligne, Optional.ofNullable(libelles.get(ligne.cle())))).toList(), nonAttribues);
    }

    private Map<String, ValeurCatalogueVue> libelles(LocataireId locataire) {
        return catalogues.catalogueOrganismes(locataire).map(catalogue -> valeurs.valeurs(locataire, catalogue)).orElse(List.of()).stream()
                .collect(Collectors.toMap(valeur -> valeur.id().toString(), Function.identity(), (premiere, seconde) -> premiere));
    }

    private static LigneVentileeVue ligne(LigneVentilee ligne, Optional<ValeurCatalogueVue> valeur) {
        return new LigneVentileeVue(new LigneVentileeVue.Valeur(ligne.cle(), valeur.map(ValeurCatalogueVue::code).orElse(ligne.cle()),
                Optional.empty(), valeur.map(ValeurCatalogueVue::libelles).orElse(Map.of()), Optional.empty()),
                new ResultatIndicateurVue.Calcul(ligne.taux().numerateur(), ligne.taux().denominateur(), ligne.taux().valeur()));
    }
}
