package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.vue.IndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.service.VentilationTaux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.LigneVentilee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.application.vue.AttributionInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.exposition.application.vue.CasAttribuableVue;
import ca.vinaitsolution.pci.exposition.application.vue.CompteInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.ValeurInterventionVue;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Attribue les cas d'une installation à l'intervention qui les précède (ST-21, ADR 0033) : cas retenus (surveillance), valeur de
 * l'intervention attribuée et interventions par valeur (exposition), regroupement (domaine). Un cas sans intervention attribuable, ou
 * dont l'intervention n'a pas de valeur pour l'axe, est « non attribué ».
 */
public class AttributionInterventionsGestionnaire {

    /** Plafond de cas d'un calcul : au-delà, le calcul est refusé (même principe que la ventilation par séjour, ADR 0027). */
    public static final int CAS_MAXIMAUX = 20_000;

    private final StatistiquesCas statistiques;
    private final VentilationInterventions interventions;

    public AttributionInterventionsGestionnaire(StatistiquesCas statistiques, VentilationInterventions interventions) {
        this.statistiques = statistiques;
        this.interventions = interventions;
    }

    public AttributionCasGestionnaire.Ventilation ventiler(LocataireId locataire, IndicateurVue.FormuleVue formule, AxeInterventionVue axe,
                                                         PeriodePresenceVue periode) {
        UUID type = formule.typeExpositionId().orElseThrow(() -> new VentilationImpossible(VentilationImpossible.DENOMINATEUR_INTERVENTION));
        List<CasListeVue> cas = statistiques.casRetenus(locataire, new FiltreStatistiquesVue(formule.programmeId(),
                Optional.of(Set.of(periode.installationId())), periode.debut(), periode.fin()), new HashSet<>(formule.etats()), CAS_MAXIMAUX + 1);
        if (cas.size() > CAS_MAXIMAUX) {
            throw new VentilationImpossible(VentilationImpossible.TROP_DE_CAS);
        }
        Map<UUID, ValeurInterventionVue> attribuees = interventions.attribuer(locataire, new AttributionInterventionsVue(type, axe, cas.stream()
                .map(ligne -> new CasAttribuableVue(ligne.casId(), ligne.patientId(), periode.installationId(), ligne.debut())).toList()));
        List<CompteInterventionsVue> comptes = interventions.interventions(locataire, axe, new PeriodeInterventionsVue(type,
                periode.installationId(), periode.debut(), periode.fin()));
        Map<String, ValeurInterventionVue> valeurs = new HashMap<>();
        attribuees.values().forEach(valeur -> valeurs.put(valeur.cle(), valeur));
        comptes.forEach(compte -> valeurs.putIfAbsent(compte.valeur().cle(), compte.valeur()));
        Map<String, Long> numerateurs = attribuees.values().stream().collect(Collectors.groupingBy(ValeurInterventionVue::cle, Collectors.counting()));
        Map<String, Long> denominateurs = comptes.stream().collect(Collectors.toMap(compte -> compte.valeur().cle(),
                CompteInterventionsVue::interventions, Long::sum));
        return new AttributionCasGestionnaire.Ventilation(VentilationTaux.ventiler(numerateurs, denominateurs, formule.multiplicateur()).stream()
                .map(ligne -> ligne(valeurs.get(ligne.cle()), ligne)).toList(), cas.size() - (long) attribuees.size());
    }

    private static LigneVentileeVue ligne(ValeurInterventionVue valeur, LigneVentilee ligne) {
        return new LigneVentileeVue(new LigneVentileeVue.Valeur(valeur.cle(), valeur.code(), valeur.nom(), Map.of(), Optional.empty()),
                new ResultatIndicateurVue.Calcul(ligne.taux().numerateur(), ligne.taux().denominateur(), ligne.taux().valeur()));
    }
}
