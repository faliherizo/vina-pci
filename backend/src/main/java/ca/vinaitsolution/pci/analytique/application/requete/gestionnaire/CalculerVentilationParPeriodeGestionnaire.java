package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.mappeur.ExerciceVueMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.application.vue.VentilationParPeriodeVue;
import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.exception.ExerciceIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;
import ca.vinaitsolution.pci.analytique.domaine.valeur.BornesPeriode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.Optional;
import java.util.UUID;

/**
 * Taux ventilé croisé avec les périodes financières (ST-27, A.7.5, B.2.6) : la ventilation de l'axe (ST-16 b, ST-21, ST-24) sur
 * l'exercice, puis sur chaque période. Chaque cellule garde la règle de dénominateur de son axe (H-1) ; croiser la période avec
 * elle-même n'a pas de sens et est refusé.
 */
public class CalculerVentilationParPeriodeGestionnaire {

    static final String CROISEMENT_IDENTIQUE = "analytique.ventilation.croisement-identique";

    private final CalculerIndicateurVentileGestionnaire ventilation;
    private final ExerciceFinancierRepository exercices;

    public CalculerVentilationParPeriodeGestionnaire(CalculerIndicateurVentileGestionnaire ventilation,
                                                     ExerciceFinancierRepository exercices) {
        this.ventilation = ventilation;
        this.exercices = exercices;
    }

    public Optional<VentilationParPeriodeVue> traiter(CalculerIndicateurVentileRequete requete) {
        if (requete.axe().filter(AxeVentilation.PERIODE_FINANCIERE.name()::equals).isPresent()) {
            throw ValidationEchouee.surLeChamp("axe", CROISEMENT_IDENTIQUE);
        }
        UUID id = requete.exercice().orElseThrow(() -> ValidationEchouee.surLeChamp("exerciceId",
                CalculerIndicateurVentileGestionnaire.EXERCICE_REQUIS));
        ExerciceFinancier exercice = exercices.charger(requete.calcul().locataire(), new ExerciceId(id))
                .orElseThrow(ExerciceIntrouvable::new);
        return ventiler(requete, exercice.bornes()).map(global -> new VentilationParPeriodeVue(global, exercice.periodes().stream()
                .map(periode -> new VentilationParPeriodeVue.Colonne(ExerciceVueMappeur.periode(periode),
                        ventiler(requete, periode.bornes()).orElseThrow(IndicateurIntrouvable::new)))
                .toList()));
    }

    private Optional<ResultatVentileVue> ventiler(CalculerIndicateurVentileRequete requete, BornesPeriode bornes) {
        CalculerIndicateurRequete base = requete.calcul();
        return ventilation.traiter(new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(base.locataire(),
                base.indicateur(), base.installation(), Optional.of(bornes.debut()), Optional.of(bornes.fin())), requete.axe(),
                Optional.empty()));
    }
}
