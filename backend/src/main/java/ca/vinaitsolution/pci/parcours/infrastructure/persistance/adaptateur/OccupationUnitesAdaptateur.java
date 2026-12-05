package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.port.OccupationUnites;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceUniteVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourJourVue;
import ca.vinaitsolution.pci.parcours.domaine.service.Occupation;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.SejourDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.MouvementSejourEnregistrement;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Occupation des unités en base (ST-36 b) : mouvements lus en JPQL portable (ADR 0039), présences calculées par le domaine
 * ({@link Occupation}) ; filtrées par tenant, la RLS reste le second rideau. Les identifiants de séjours sont envoyés par lots de
 * 1 000, plafond d'une liste {@code IN} sous Oracle ; les séjours présents sur une période sont lus par pages de même taille.
 */
@Repository
public class OccupationUnitesAdaptateur implements OccupationUnites {

    static final int LOT = 1_000;

    /** Curseur initial de la lecture par pages : l'identifiant nul précède tout identifiant de séjour. */
    private static final UUID DEBUT = new UUID(0L, 0L);

    private final SejourDepot depot;
    private final PorteeLocataire portee;

    public OccupationUnitesAdaptateur(SejourDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<SejourJourVue, UUID> unites(LocataireId locataire, Set<SejourJourVue> demandes) {
        if (demandes.isEmpty()) {
            return Map.of();
        }
        portee.appliquer(locataire);
        List<UUID> sejours = demandes.stream().map(SejourJourVue::sejourId).distinct().toList();
        List<MouvementSejourEnregistrement> lus = new ArrayList<>();
        for (int depart = 0; depart < sejours.size(); depart += LOT) {
            lus.addAll(depot.mouvementsDesSejours(locataire.valeur(), sejours.subList(depart, Math.min(depart + LOT, sejours.size()))));
        }
        Map<UUID, List<Mouvement>> historiques = historiques(lus);
        Map<SejourJourVue, UUID> unites = new HashMap<>();
        demandes.forEach(demande -> Optional.ofNullable(historiques.get(demande.sejourId()))
                .flatMap(mouvements -> Occupation.uniteLe(mouvements, demande.jour()))
                .ifPresent(unite -> unites.put(demande, unite.valeur())));
        return Map.copyOf(unites);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PresenceUniteVue> patientsJours(LocataireId locataire, PeriodePresenceVue periode) {
        portee.appliquer(locataire);
        LocalDate apres = periode.fin().plusDays(1);
        Map<UniteRef, Long> jours = new HashMap<>();
        SejourDepot.Presence presence = new SejourDepot.Presence(periode.installationId(), apres.atStartOfDay(),
                periode.debut().plusDays(1).atStartOfDay());
        UUID curseur = DEBUT;
        List<UUID> lot;
        do {
            lot = depot.sejoursPresents(locataire.valeur(), presence, curseur, Limit.of(LOT));
            if (!lot.isEmpty()) {
                cumuler(depot.mouvementsDesSejours(locataire.valeur(), lot), periode.debut(), apres, jours);
                curseur = lot.getLast();
            }
        } while (lot.size() == LOT);
        return jours.entrySet().stream().map(entree -> new PresenceUniteVue(entree.getKey().valeur(), entree.getValue())).toList();
    }

    /** Ajoute les jours de présence par unité des séjours lus, du premier jour inclus à {@code apres} exclu. */
    private static void cumuler(List<MouvementSejourEnregistrement> lus, LocalDate debut, LocalDate apres, Map<UniteRef, Long> jours) {
        historiques(lus).values().forEach(mouvements -> Occupation.joursParUnite(mouvements, debut, apres)
                .forEach((unite, compte) -> jours.merge(unite, compte, Long::sum)));
    }

    /** Historique de chaque séjour, mouvements dans l'ordre de leur rang. */
    private static Map<UUID, List<Mouvement>> historiques(List<MouvementSejourEnregistrement> lus) {
        return lus.stream().sorted(Comparator.comparingInt(MouvementSejourEnregistrement::rang))
                .collect(Collectors.groupingBy(MouvementSejourEnregistrement::sejourId,
                        Collectors.mapping(OccupationUnitesAdaptateur::mouvement, Collectors.toList())));
    }

    private static Mouvement mouvement(MouvementSejourEnregistrement lu) {
        return new Mouvement(new UniteRef(lu.uniteId()), lu.debut(), NatureMouvement.valueOf(lu.nature()), Optional.ofNullable(lu.annuleLe()));
    }
}
