package ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.laboratoire.application.port.HistoriqueResultats;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.FaitsResultatGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.SimulerVersionRequete;
import ca.vinaitsolution.pci.surveillance.application.vue.SimulationVue;
import ca.vinaitsolution.pci.surveillance.domaine.exception.DefinitionIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Simule une version sur les résultats déjà reçus (ST-03, CA-3) : compte les candidats sans créer de cas ni de trace. */
public class SimulerVersionGestionnaire {

    public static final int JOURS_MAXIMUM = 90;
    public static final int RESULTATS_MAXIMUM = 10_000;
    static final String PERIODE_INVALIDE = "surveillance.simulation.periode-invalide";

    private final DefinitionRepository definitions;
    private final HistoriqueResultats historique;
    private final FaitsResultatGestionnaire faits;
    private final Horloge horloge;

    public SimulerVersionGestionnaire(DefinitionRepository definitions, HistoriqueResultats historique,
                                      FaitsResultatGestionnaire faits, Horloge horloge) {
        this.definitions = definitions;
        this.historique = historique;
        this.faits = faits;
        this.horloge = horloge;
    }

    /** Vue unique de taille fixe, calculée sur au plus {@value #RESULTATS_MAXIMUM} résultats : lecture bornée. */
    @ReferentielBorne
    public SimulationVue traiter(SimulerVersionRequete requete) {
        if (requete.jours() < 1 || requete.jours() > JOURS_MAXIMUM) {
            throw ValidationEchouee.surLeChamp("jours", PERIODE_INVALIDE);
        }
        Version version = definitions.charger(requete.locataire(), new DefinitionId(requete.definition()))
                .flatMap(definition -> definition.version(requete.numero())).orElseThrow(DefinitionIntrouvable::new);
        LocalDateTime fin = LocalDateTime.of(horloge.aujourdhui().plusDays(1), LocalTime.MIDNIGHT);
        List<ResultatHistoriqueVue> resultats = historique.prelevesEntre(requete.locataire(), fin.minusDays(requete.jours()),
                fin, RESULTATS_MAXIMUM);
        long candidats = resultats.stream().filter(resultat -> version.criteres()
                .sontSatisfaits(faits.faits(requete.locataire(), resultat, faits.sejour(requete.locataire(), resultat)))).count();
        return new SimulationVue(resultats.size(), Math.toIntExact(candidats), resultats.size() == RESULTATS_MAXIMUM);
    }
}
