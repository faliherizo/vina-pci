package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.port.CoPresences;
import ca.vinaitsolution.pci.parcours.application.vue.CoPresenceVue;
import ca.vinaitsolution.pci.parcours.domaine.service.CoPresence;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.SejourDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.SejourVoisinEnregistrement;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur.HistoriqueMappeur;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Co-présences (ST-17) en JPQL portable (ADR 0039 ; ST-70 d), dans la portée du tenant (RLS) : séjours du patient index et séjours
 * voisins lus par pages bornées, intervalles calculés par le domaine ({@link CoPresence}) ; au plus {@link ReferentielBorne#MAXIMUM}
 * lignes, de la plus ancienne à la plus récente.
 */
@Component
public class CoPresencesAdaptateur implements CoPresences {

    static final int LOT = 1_000;

    /** Curseur initial de la lecture par pages : l'identifiant nul précède tout identifiant de séjour. */
    private static final UUID DEBUT = new UUID(0L, 0L);
    private static final Comparator<CoPresenceVue> ORDRE = Comparator.comparing(CoPresenceVue::debut)
            .thenComparing(presence -> presence.patientId().toString());

    private final SejourDepot depot;
    private final PorteeLocataire portee;

    public CoPresencesAdaptateur(SejourDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    @ReferentielBorne
    public List<CoPresenceVue> coPresences(LocataireId locataire, String patientIndex, Periode periode) {
        portee.appliquer(locataire);
        UUID patient = UUID.fromString(patientIndex);
        List<UUID> sejours = depot.sejoursDuPatient(locataire.valeur(), patient, periode, Limit.of(ReferentielBorne.MAXIMUM));
        if (sejours.isEmpty()) {
            return List.of();
        }
        List<CoPresence.Intervalle> index = HistoriqueMappeur.historiques(depot.mouvementsDesSejours(locataire.valeur(), sejours))
                .values().stream().flatMap(mouvements -> CoPresence.intervalles(mouvements, periode.debut(), periode.fin()).stream())
                .toList();
        return voisins(locataire.valeur(), voisinage(patient, index), index).stream().sorted(ORDRE).limit(ReferentielBorne.MAXIMUM)
                .toList();
    }

    /** Intervalles communs de chaque séjour voisin, lus page après page. */
    private List<CoPresenceVue> voisins(UUID locataire, SejourDepot.Voisinage voisinage, List<CoPresence.Intervalle> index) {
        List<CoPresenceVue> trouvees = new ArrayList<>();
        UUID curseur = DEBUT;
        List<SejourVoisinEnregistrement> lot;
        do {
            lot = depot.voisins(locataire, voisinage, curseur, Limit.of(LOT));
            if (!lot.isEmpty()) {
                trouvees.addAll(communs(locataire, lot, voisinage, index));
                curseur = lot.getLast().id();
            }
        } while (lot.size() == LOT);
        return trouvees;
    }

    private List<CoPresenceVue> communs(UUID locataire, List<SejourVoisinEnregistrement> lot, SejourDepot.Voisinage voisinage,
                                        List<CoPresence.Intervalle> index) {
        Map<UUID, List<Mouvement>> historiques = HistoriqueMappeur.historiques(depot.mouvementsDesSejours(locataire,
                lot.stream().map(SejourVoisinEnregistrement::id).toList()));
        return lot.stream().flatMap(voisin -> CoPresence.communs(index, CoPresence.intervalles(
                        historiques.get(voisin.id()), voisinage.debut(), voisinage.fin())).stream()
                .map(commun -> new CoPresenceVue(voisin.patientId(), voisin.installationId(), commun.unite().valeur(), commun.debut(),
                        commun.fin()))).toList();
    }

    private static SejourDepot.Voisinage voisinage(UUID patient, List<CoPresence.Intervalle> index) {
        LocalDateTime debut = index.stream().map(CoPresence.Intervalle::debut).min(Comparator.naturalOrder()).orElseThrow();
        LocalDateTime fin = index.stream().map(CoPresence.Intervalle::fin).max(Comparator.naturalOrder()).orElseThrow();
        return new SejourDepot.Voisinage(patient, index.stream().map(intervalle -> intervalle.unite().valeur()).distinct().toList(),
                debut, fin);
    }
}
