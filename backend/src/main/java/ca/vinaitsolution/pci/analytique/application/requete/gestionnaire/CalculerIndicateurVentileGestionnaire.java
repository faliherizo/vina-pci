package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.PorteeAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.mappeur.ExerciceVueMappeur;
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
import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Taux ventilé (ST-16 b, règles 9, 10, 12 et 13 ; ADR 0027) : le taux global de ST-08 (portée, période, indicateur du tenant), puis
 * ses lignes — par spécialité ou par médecin, cas attribués à la valeur de leur séjour sur les patients-jours de cette valeur ; par
 * période financière, le même calcul pour chaque période de l'exercice, le taux global portant sur l'exercice entier.
 */
public class CalculerIndicateurVentileGestionnaire {

    static final String AXE_INCONNU = "analytique.ventilation.axe-inconnu";
    static final String EXERCICE_REQUIS = "analytique.ventilation.exercice-requis";
    private static final String PATIENTS_JOURS = new Denominateur.PatientsJours().nom();

    private final CalculerIndicateurGestionnaire calcul;
    private final AttributionCasGestionnaire attribution;
    private final ExerciceFinancierRepository exercices;
    private final PorteeAnalytiqueGestionnaire portee;

    public CalculerIndicateurVentileGestionnaire(CalculerIndicateurGestionnaire calcul, AttributionCasGestionnaire attribution,
                                                 ExerciceFinancierRepository exercices, PorteeAnalytiqueGestionnaire portee) {
        this.calcul = calcul;
        this.attribution = attribution;
        this.exercices = exercices;
        this.portee = portee;
    }

    public Optional<ResultatVentileVue> traiter(CalculerIndicateurVentileRequete requete) {
        AxeVentilation axe = requete.axe().flatMap(AxeVentilation::parNom)
                .orElseThrow(() -> ValidationEchouee.surLeChamp("axe", AXE_INCONNU));
        CalculerIndicateurRequete base = requete.calcul();
        UUID installation = base.installation().orElseThrow(() -> ValidationEchouee.surLeChamp("installationId",
                CalculerIndicateurGestionnaire.INSTALLATION_REQUISE));
        if (axe == AxeVentilation.MEDECIN) {
            portee.exigerVentilationMedecin(installation);
        }
        if (axe == AxeVentilation.PERIODE_FINANCIERE) {
            return parPeriode(base, exercice(base, requete.exercice()));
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
        AttributionCasGestionnaire.Ventilation ventilation = attribution.ventiler(locataire, global.indicateur().formule(), axe,
                new PeriodePresenceVue(global.installationId(), global.debut(), global.fin()));
        return new ResultatVentileVue(global, axe.code(), ventilation.lignes(), ventilation.nonAttribues());
    }
}
