package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.PorteeAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.mappeur.ExerciceVueMappeur;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionVentilationGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.exception.ExerciceIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;
import ca.vinaitsolution.pci.analytique.domaine.valeur.BornesPeriode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PeriodeFinanciere;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Taux ventilé (ST-16 b, règles 9, 10, 12 et 13 ; ADR 0027) : le taux global de ST-08 (portée, période, indicateur du tenant), puis
 * ses lignes — par spécialité ou par médecin, cas attribués à la valeur de leur séjour sur les patients-jours de cette valeur ; par
 * période financière, le même calcul pour chaque période de l'exercice, le taux global portant sur l'exercice entier. Un axe doté d'une
 * stratégie autonome (ST-36 : mission) lui est délégué.
 */
public class CalculerIndicateurVentileGestionnaire {

    static final String AXE_INCONNU = "analytique.ventilation.axe-inconnu";
    static final String EXERCICE_REQUIS = "analytique.ventilation.exercice-requis";
    private static final String PATIENTS_JOURS = new Denominateur.PatientsJours().nom();

    private static final Set<AxeVentilation> AXES_INTERVENTION = Set.of(AxeVentilation.CHIRURGIEN, AxeVentilation.TYPE_CHIRURGIE);
    private static final Set<AxeVentilation> AXES_NOMINATIFS = Set.of(AxeVentilation.MEDECIN, AxeVentilation.CHIRURGIEN);

    private final CalculerIndicateurGestionnaire calcul;
    private final AttributionVentilationGestionnaire attributions;
    private final ExerciceFinancierRepository exercices;
    private final PorteeAnalytiqueGestionnaire portee;

    public CalculerIndicateurVentileGestionnaire(CalculerIndicateurGestionnaire calcul, AttributionVentilationGestionnaire attributions,
                                                 ExerciceFinancierRepository exercices, PorteeAnalytiqueGestionnaire portee) {
        this.calcul = calcul;
        this.attributions = attributions;
        this.exercices = exercices;
        this.portee = portee;
    }

    public Optional<ResultatVentileVue> traiter(CalculerIndicateurVentileRequete requete) {
        AxeVentilation axe = requete.axe().flatMap(AxeVentilation::parNom)
                .orElseThrow(() -> ValidationEchouee.surLeChamp("axe", AXE_INCONNU));
        return attributions.autonome(axe).map(strategie -> strategie.ventiler(requete)).orElseGet(() -> parAttribution(requete, axe));
    }

    /** Axes attribués par séjour, intervention, pathogène, ou période financière : une installation est exigée. */
    private Optional<ResultatVentileVue> parAttribution(CalculerIndicateurVentileRequete requete, AxeVentilation axe) {
        CalculerIndicateurRequete base = requete.calcul();
        UUID installation = base.installation().orElseThrow(() -> ValidationEchouee.surLeChamp("installationId",
                CalculerIndicateurGestionnaire.INSTALLATION_REQUISE));
        if (AXES_NOMINATIFS.contains(axe)) {
            portee.exigerVentilationMedecin(installation);
        }
        if (axe == AxeVentilation.PERIODE_FINANCIERE) {
            return parPeriode(base, exercice(base, requete.exercice()));
        }
        if (axe == AxeVentilation.PATHOGENE) {
            return calcul.traiter(base).map(global -> parPathogene(base.locataire(), global));
        }
        if (AXES_INTERVENTION.contains(axe)) {
            return calcul.traiter(base).map(global -> parIntervention(base.locataire(), global, new AxeInterventionVue(axe.name())));
        }
        return calcul.traiter(base).map(global -> parSejour(base.locataire(), global, new AxeSejourVue(axe.name())));
    }

    private ExerciceFinancier exercice(CalculerIndicateurRequete base, Optional<UUID> exercice) {
        UUID id = exercice.orElseThrow(() -> ValidationEchouee.surLeChamp("exerciceId", EXERCICE_REQUIS));
        return exercices.charger(base.locataire(), new ExerciceId(id)).orElseThrow(ExerciceIntrouvable::new);
    }

    private Optional<ResultatVentileVue> parPeriode(CalculerIndicateurRequete base, ExerciceFinancier exercice) {
        return calculer(base, exercice.bornes()).map(global -> new ResultatVentileVue(global, AxeVentilation.PERIODE_FINANCIERE.name(),
                exercice.periodes().stream().map(periode -> ligne(periode, calculer(base, periode.bornes())
                        .orElseThrow(IndicateurIntrouvable::new))).toList(), 0));
    }

    private Optional<ResultatIndicateurVue> calculer(CalculerIndicateurRequete base, BornesPeriode bornes) {
        return calcul.traiter(new CalculerIndicateurRequete(base.locataire(), base.indicateur(), base.installation(),
                Optional.of(bornes.debut()), Optional.of(bornes.fin())));
    }

    private static LigneVentileeVue ligne(PeriodeFinanciere periode, ResultatIndicateurVue resultat) {
        String numero = String.valueOf(periode.numero());
        return new LigneVentileeVue(new LigneVentileeVue.Valeur(numero, numero, Optional.empty(), Map.of(),
                Optional.of(ExerciceVueMappeur.periode(periode))), resultat.calcul());
    }

    private ResultatVentileVue parSejour(LocataireId locataire, ResultatIndicateurVue global, AxeSejourVue axe) {
        if (!PATIENTS_JOURS.equals(global.indicateur().formule().denominateur())) {
            throw new VentilationImpossible(VentilationImpossible.DENOMINATEUR);
        }
        AttributionCasGestionnaire.Ventilation ventilation = attributions.sejours().ventiler(locataire, global.indicateur().formule(), axe,
                new PeriodePresenceVue(global.installationId().orElseThrow(), global.debut(), global.fin()));
        return new ResultatVentileVue(global, axe.code(), ventilation.lignes(), ventilation.nonAttribues());
    }

    /** ST-24 : chaque organisme sur le dénominateur du taux global (H-3). */
    private ResultatVentileVue parPathogene(LocataireId locataire, ResultatIndicateurVue global) {
        AttributionCasGestionnaire.Ventilation ventilation = attributions.pathogenes().ventiler(locataire, global.indicateur().formule(),
                new PeriodePresenceVue(global.installationId().orElseThrow(), global.debut(), global.fin()), global.calcul().denominateur());
        return new ResultatVentileVue(global, AxeVentilation.PATHOGENE.name(), ventilation.lignes(), ventilation.nonAttribues());
    }

    /** ST-21 : seul un indicateur rapporté à un type d'exposition (interventions) se ventile par intervention. */
    private ResultatVentileVue parIntervention(LocataireId locataire, ResultatIndicateurVue global, AxeInterventionVue axe) {
        if (PATIENTS_JOURS.equals(global.indicateur().formule().denominateur())) {
            throw new VentilationImpossible(VentilationImpossible.DENOMINATEUR_INTERVENTION);
        }
        AttributionCasGestionnaire.Ventilation ventilation = attributions.interventions().ventiler(locataire, global.indicateur().formule(),
                axe, new PeriodePresenceVue(global.installationId().orElseThrow(), global.debut(), global.fin()));
        return new ResultatVentileVue(global, axe.code(), ventilation.lignes(), ventilation.nonAttribues());
    }
}
