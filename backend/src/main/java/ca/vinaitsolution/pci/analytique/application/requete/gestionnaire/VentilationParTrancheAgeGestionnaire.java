package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.port.StrategieVentilation;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;
import ca.vinaitsolution.pci.analytique.domaine.service.VentilationTaux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;
import ca.vinaitsolution.pci.analytique.domaine.valeur.LigneVentilee;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TrancheAge;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;
import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Taux ventilé par tranche d'âge (ST-36 b, C-68, Q-76) : les cas et les patients-jours par âge à l'admission (axe de séjour {@code AGE},
 * règles de ST-16 b) sont cumulés dans les tranches définies par le tenant. Les cas d'un séjour sans âge, ou d'un âge inférieur à la
 * première borne, sont non attribués ; leurs patients-jours restent au taux global. Sans tranches définies : 422.
 */
public class VentilationParTrancheAgeGestionnaire implements StrategieVentilation {

    private final TauxGlobalSejourGestionnaire taux;
    private final AttributionCasGestionnaire attribution;
    private final TranchesAgeRepository tranches;

    public VentilationParTrancheAgeGestionnaire(TauxGlobalSejourGestionnaire taux, AttributionCasGestionnaire attribution,
                                                TranchesAgeRepository tranches) {
        this.taux = taux;
        this.attribution = attribution;
        this.tranches = tranches;
    }

    @Override
    public Optional<ResultatVentileVue> ventiler(CalculerIndicateurVentileRequete requete) {
        TranchesAge definies = tranches.charger(requete.calcul().locataire())
                .orElseThrow(() -> new VentilationImpossible(VentilationImpossible.TRANCHES_AGE_NON_DEFINIES));
        return taux.traiter(requete.calcul()).map(global -> regrouper(global, definies, attribution.ventiler(requete.calcul().locataire(),
                global.indicateur().formule(), AxeSejourVue.AGE, TauxGlobalSejourGestionnaire.periode(global))));
    }

    private static ResultatVentileVue regrouper(ResultatIndicateurVue global, TranchesAge definies,
                                                AttributionCasGestionnaire.Ventilation parAge) {
        Map<String, Long> numerateurs = new HashMap<>();
        Map<String, Long> denominateurs = new HashMap<>();
        Map<String, TrancheAge> parCle = new HashMap<>();
        long nonAttribues = parAge.nonAttribues();
        for (LigneVentileeVue ligne : parAge.lignes()) {
            Optional<TrancheAge> tranche = definies.tranche(Integer.parseInt(ligne.valeur().code()));
            if (tranche.isEmpty()) {
                nonAttribues += ligne.calcul().numerateur();
                continue;
            }
            parCle.put(tranche.get().cle(), tranche.get());
            numerateurs.merge(tranche.get().cle(), ligne.calcul().numerateur(), Long::sum);
            denominateurs.merge(tranche.get().cle(), ligne.calcul().denominateur(), Long::sum);
        }
        return new ResultatVentileVue(global, AxeVentilation.TRANCHE_AGE.name(), VentilationTaux.ventiler(numerateurs, denominateurs,
                global.indicateur().formule().multiplicateur()).stream().map(ligne -> ligne(parCle.get(ligne.cle()), ligne)).toList(),
                nonAttribues);
    }

    private static LigneVentileeVue ligne(TrancheAge tranche, LigneVentilee ligne) {
        return new LigneVentileeVue(new LigneVentileeVue.Valeur(ligne.cle(), tranche.code(), Optional.empty(), Map.of(), Optional.empty()),
                new ResultatIndicateurVue.Calcul(ligne.taux().numerateur(), ligne.taux().denominateur(), ligne.taux().valeur()));
    }
}
