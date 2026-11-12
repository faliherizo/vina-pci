package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.PorteeAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerCourbeRequete;
import ca.vinaitsolution.pci.analytique.application.vue.CourbeVue;
import ca.vinaitsolution.pci.analytique.domaine.service.CourbeCas;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Granularite;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Periode;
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

/**
 * Courbe épidémique d'un programme et ventilation par installation (ST-08, CA-4 ; EF-007, EF-008), dans la portée : une
 * installation demandée hors portée répond 404 ; une portée vide rend une courbe nulle sans lecture.
 */
public class CalculerCourbeGestionnaire {

    static final String PROGRAMME_REQUIS = "analytique.courbe.programme-requis";
    static final String GRANULARITE_INCONNUE = "analytique.courbe.granularite-inconnue";

    private final StatistiquesCas statistiques;
    private final PorteeAnalytiqueGestionnaire portee;

    public CalculerCourbeGestionnaire(StatistiquesCas statistiques, PorteeAnalytiqueGestionnaire portee) {
        this.statistiques = statistiques;
        this.portee = portee;
    }

    public Optional<CourbeVue> traiter(CalculerCourbeRequete requete) {
        UUID programme = requete.programme().orElseThrow(() -> ValidationEchouee.surLeChamp("programmeId", PROGRAMME_REQUIS));
        Periode periode = Periode.saisie(requete.debut(), requete.fin());
        Granularite granularite = requete.granularite().map(nom -> Granularite.parNom(nom)
                .orElseThrow(() -> ValidationEchouee.surLeChamp("granularite", GRANULARITE_INCONNUE))).orElse(Granularite.JOUR);
        Optional<Set<UUID>> perimetre = portee.perimetre(requete.installation());
        boolean estVide = perimetre.filter(Set::isEmpty).isPresent();
        FiltreStatistiquesVue filtre = new FiltreStatistiquesVue(programme, perimetre, periode.debut(), periode.fin());
        Map<LocalDate, Long> parJour = estVide ? Map.of() : statistiques.parJour(requete.locataire(), filtre).stream()
                .collect(Collectors.toMap(CompteJourVue::jour, CompteJourVue::cas));
        List<CourbeVue.Ventilation> ventilation = estVide ? List.of() : statistiques.parInstallation(requete.locataire(), filtre).stream()
                .map(compte -> new CourbeVue.Ventilation(compte.installationId(), compte.cas())).toList();
        return Optional.of(new CourbeVue(programme, granularite.name(), CourbeCas.construire(parJour, periode, granularite).stream()
                .map(point -> new CourbeVue.Point(point.debut(), point.cas())).toList(), ventilation));
    }
}
