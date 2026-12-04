package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.vue.IndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.OccupationUnites;
import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceUniteVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourJourVue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourJourVue;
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
 * Attribue les cas d'une installation à l'unité que leur séjour occupait le jour de leur début (ST-36 b ; ADR 0027) : cas par séjour
 * et par jour (surveillance), unité occupée et patients-jours par unité (parcours). Un cas sans séjour, ou dont le séjour n'a aucun
 * mouvement effectif, est « non attribué ».
 */
public class AttributionUnitesGestionnaire {

    private final StatistiquesCas statistiques;
    private final OccupationUnites occupation;

    /** Cas et patients-jours par unité (identifiant de l'unité), cas non attribués. */
    public record Repartition(Map<UUID, Long> numerateurs, Map<UUID, Long> denominateurs, long nonAttribues) {

        public Repartition {
            numerateurs = Map.copyOf(numerateurs);
            denominateurs = Map.copyOf(denominateurs);
        }
    }

    public AttributionUnitesGestionnaire(StatistiquesCas statistiques, OccupationUnites occupation) {
        this.statistiques = statistiques;
        this.occupation = occupation;
    }

    public Repartition repartir(LocataireId locataire, IndicateurVue.FormuleVue formule, PeriodePresenceVue periode) {
        List<CompteSejourJourVue> comptes = statistiques.parSejourEtJour(locataire, new FiltreStatistiquesVue(formule.programmeId(),
                Optional.of(Set.of(periode.installationId())), periode.debut(), periode.fin()), new HashSet<>(formule.etats()));
        Set<SejourJourVue> demandes = comptes.stream().flatMap(compte -> compte.sejourId().map(sejour -> new SejourJourVue(sejour,
                compte.debut())).stream()).collect(Collectors.toSet());
        if (demandes.stream().map(SejourJourVue::sejourId).distinct().count() > VentilationSejours.SEJOURS_MAXIMAUX) {
            throw new VentilationImpossible(VentilationImpossible.TROP_DE_SEJOURS);
        }
        Map<SejourJourVue, UUID> unites = occupation.unites(locataire, demandes);
        Map<UUID, Long> numerateurs = new HashMap<>();
        long nonAttribues = 0;
        for (CompteSejourJourVue compte : comptes) {
            Optional<UUID> unite = compte.sejourId().map(sejour -> unites.get(new SejourJourVue(sejour, compte.debut())));
            if (unite.isEmpty()) {
                nonAttribues += compte.cas();
                continue;
            }
            numerateurs.merge(unite.get(), compte.cas(), Long::sum);
        }
        Map<UUID, Long> denominateurs = occupation.patientsJours(locataire, periode).stream()
                .collect(Collectors.toMap(PresenceUniteVue::uniteId, PresenceUniteVue::patientsJours, Long::sum));
        return new Repartition(numerateurs, denominateurs, nonAttribues);
    }
}
