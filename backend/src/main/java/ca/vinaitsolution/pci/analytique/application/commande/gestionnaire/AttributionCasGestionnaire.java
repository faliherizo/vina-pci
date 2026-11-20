package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.vue.IndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.service.VentilationTaux;
import ca.vinaitsolution.pci.analytique.domaine.valeur.LigneVentilee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceAxeVue;
import ca.vinaitsolution.pci.parcours.application.vue.ValeurAxeVue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourVue;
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
 * Attribue les cas d'une installation à la valeur de leur séjour (ST-16 b, règles 9 et 10 ; ADR 0027) : cas par séjour (surveillance),
 * valeurs et patients-jours par valeur (parcours), regroupement (domaine). Les cas sans séjour ou sans valeur sont « non attribués ».
 */
public class AttributionCasGestionnaire {

    private final StatistiquesCas statistiques;
    private final VentilationSejours sejours;

    /** Lignes par valeur de l'axe, triées par clé, et nombre de cas non attribués. */
    public record Ventilation(List<LigneVentileeVue> lignes, long nonAttribues) {

        public Ventilation {
            lignes = List.copyOf(lignes);
        }
    }

    public AttributionCasGestionnaire(StatistiquesCas statistiques, VentilationSejours sejours) {
        this.statistiques = statistiques;
        this.sejours = sejours;
    }

    public Ventilation ventiler(LocataireId locataire, IndicateurVue.FormuleVue formule, AxeSejourVue axe, PeriodePresenceVue periode) {
        Attribution attribution = attribuer(locataire, formule, axe, periode);
        List<PresenceAxeVue> presences = sejours.patientsJours(locataire, axe, periode);
        Map<String, ValeurAxeVue> valeurs = new HashMap<>(attribution.valeurs());
        presences.forEach(presence -> valeurs.putIfAbsent(presence.valeur().cle(), presence.valeur()));
        Map<String, Long> denominateurs = presences.stream().collect(Collectors.toMap(presence -> presence.valeur().cle(),
                PresenceAxeVue::patientsJours, Long::sum));
        return new Ventilation(VentilationTaux.ventiler(attribution.numerateurs(), denominateurs, formule.multiplicateur()).stream()
                .map(ligne -> ligne(valeurs.get(ligne.cle()), ligne)).toList(), attribution.nonAttribues());
    }

    private static LigneVentileeVue ligne(ValeurAxeVue valeur, LigneVentilee ligne) {
        return new LigneVentileeVue(new LigneVentileeVue.Valeur(valeur.cle(), valeur.code(), valeur.nom(), valeur.libelles(),
                Optional.empty()), new ResultatIndicateurVue.Calcul(ligne.taux().numerateur(), ligne.taux().denominateur(),
                ligne.taux().valeur()));
    }

    /** Cas attribués à une valeur de l'axe, valeurs rencontrées, cas non attribués (règle 10). */
    private record Attribution(Map<String, Long> numerateurs, Map<String, ValeurAxeVue> valeurs, long nonAttribues) {
    }

    private Attribution attribuer(LocataireId locataire, IndicateurVue.FormuleVue formule, AxeSejourVue axe, PeriodePresenceVue periode) {
        List<CompteSejourVue> comptes = statistiques.parSejour(locataire, new FiltreStatistiquesVue(formule.programmeId(),
                Optional.of(Set.of(periode.installationId())), periode.debut(), periode.fin()), new HashSet<>(formule.etats()));
        Set<UUID> rattaches = comptes.stream().flatMap(compte -> compte.sejourId().stream()).collect(Collectors.toSet());
        if (rattaches.size() > VentilationSejours.SEJOURS_MAXIMAUX) {
            throw new VentilationImpossible(VentilationImpossible.TROP_DE_SEJOURS);
        }
        return repartir(comptes, sejours.valeurs(locataire, axe, rattaches));
    }

    private static Attribution repartir(List<CompteSejourVue> comptes, Map<UUID, ValeurAxeVue> valeurs) {
        Map<String, Long> numerateurs = new HashMap<>();
        Map<String, ValeurAxeVue> rencontrees = new HashMap<>();
        long nonAttribues = 0;
        for (CompteSejourVue compte : comptes) {
            Optional<ValeurAxeVue> valeur = compte.sejourId().map(valeurs::get);
            if (valeur.isEmpty()) {
                nonAttribues += compte.cas();
                continue;
            }
            numerateurs.merge(valeur.get().cle(), compte.cas(), Long::sum);
            rencontrees.put(valeur.get().cle(), valeur.get());
        }
        return new Attribution(numerateurs, rencontrees, nonAttribues);
    }
}
