package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.PorteeAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.ComparerCourbesRequete;
import ca.vinaitsolution.pci.analytique.application.vue.ComparaisonCourbesVue;
import ca.vinaitsolution.pci.analytique.application.vue.CourbeVue;
import ca.vinaitsolution.pci.analytique.domaine.service.CourbeCas;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Granularite;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ModeComparaison;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Periode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.SerieComparee;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Comparaison de courbes épidémiques d'un programme (ST-35, réponse C-67 ; A.7.4) : la même courbe l'année précédente, ou une courbe
 * par installation sur la même période. Toutes les installations sont vérifiées dans la portée (404 sinon) avant la première lecture ;
 * une portée vide rend des séries nulles sans lecture.
 */
public class ComparerCourbesGestionnaire {

    static final String MODE_INCONNU = "analytique.comparaison.mode-inconnu";

    private final StatistiquesCas statistiques;
    private final PorteeAnalytiqueGestionnaire portee;

    public ComparerCourbesGestionnaire(StatistiquesCas statistiques, PorteeAnalytiqueGestionnaire portee) {
        this.statistiques = statistiques;
        this.portee = portee;
    }

    public Optional<ComparaisonCourbesVue> traiter(ComparerCourbesRequete requete) {
        UUID programme = requete.programme()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("programmeId", CalculerCourbeGestionnaire.PROGRAMME_REQUIS));
        ModeComparaison mode = requete.mode().flatMap(ModeComparaison::parNom)
                .orElseThrow(() -> ValidationEchouee.surLeChamp("mode", MODE_INCONNU));
        Periode periode = Periode.saisie(requete.debut(), requete.fin());
        Granularite granularite = requete.granularite().map(nom -> Granularite.parNom(nom).orElseThrow(() -> ValidationEchouee
                .surLeChamp("granularite", CalculerCourbeGestionnaire.GRANULARITE_INCONNUE))).orElse(Granularite.JOUR);
        List<SerieComparee> series = mode.planifier(periode, requete.installations());
        List<Optional<Set<UUID>>> perimetres = series.stream().map(serie -> portee.perimetre(serie.installation())).toList();
        return Optional.of(new ComparaisonCourbesVue(programme, mode.name(), granularite.name(), IntStream.range(0, series.size())
                .mapToObj(rang -> {
                    Periode tracee = series.get(rang).periode();
                    Map<LocalDate, Long> parJour = casParJour(requete.locataire(), new FiltreStatistiquesVue(programme, perimetres.get(rang),
                            tracee.debut(), tracee.fin()));
                    return serie(series.get(rang), parJour, granularite);
                }).toList()));
    }

    /** Cas par jour du filtre ; aucune lecture pour une portée vide. */
    private Map<LocalDate, Long> casParJour(LocataireId locataire, FiltreStatistiquesVue filtre) {
        if (filtre.installations().filter(Set::isEmpty).isPresent()) {
            return Map.of();
        }
        return statistiques.parJour(locataire, filtre).stream().collect(Collectors.toMap(CompteJourVue::jour, CompteJourVue::cas));
    }

    private static ComparaisonCourbesVue.Serie serie(SerieComparee serie, Map<LocalDate, Long> parJour, Granularite granularite) {
        Periode periode = serie.periode();
        return new ComparaisonCourbesVue.Serie(serie.installation(), periode.debut(), periode.fin(), CourbeCas.construire(parJour, periode,
                granularite).stream().map(point -> new CourbeVue.Point(point.debut(), point.cas())).toList());
    }
}
