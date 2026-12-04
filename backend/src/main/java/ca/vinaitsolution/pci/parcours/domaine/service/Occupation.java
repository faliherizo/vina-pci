package ca.vinaitsolution.pci.parcours.domaine.service;

import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Occupation des unités par un séjour (ST-36 b), d'après ses mouvements effectifs dans l'ordre de l'historique : une admission ou un
 * transfert ouvre une présence dans son unité, close par le mouvement effectif suivant (transfert ou sortie). Les jours suivent la
 * convention des patients-jours (ST-03 bis) appliquée à chaque présence : jour de début compté, jour de fin non compté ; un transfert
 * le jour J compte J pour l'unité d'arrivée. La somme par unité égale donc les patients-jours du séjour.
 */
public final class Occupation {

    private Occupation() {
    }

    /**
     * Unité occupée au jour donné : la dernière présence commencée au plus tard ce jour ; un jour antérieur à l'admission donne l'unité
     * d'admission, un jour postérieur à la sortie la dernière unité. Vide : aucun mouvement effectif d'admission ou de transfert.
     */
    public static Optional<UniteRef> uniteLe(List<Mouvement> mouvements, LocalDate jour) {
        List<Mouvement> presences = mouvements.stream().filter(Mouvement::estEffectif)
                .filter(mouvement -> mouvement.nature() != NatureMouvement.SORTIE).toList();
        return presences.stream().filter(presence -> !presence.debut().toLocalDate().isAfter(jour)).reduce((premiere, seconde) -> seconde)
                .or(() -> presences.stream().findFirst()).map(Mouvement::unite);
    }

    /** Patients-jours par unité sur la période [{@code debut}, {@code apres}[ ; une unité sans jour dans la période n'y figure pas. */
    public static Map<UniteRef, Long> joursParUnite(List<Mouvement> mouvements, LocalDate debut, LocalDate apres) {
        List<Mouvement> effectifs = mouvements.stream().filter(Mouvement::estEffectif).toList();
        Map<UniteRef, Long> jours = new HashMap<>();
        for (int rang = 0; rang < effectifs.size(); rang++) {
            Mouvement mouvement = effectifs.get(rang);
            LocalDate fin = rang + 1 < effectifs.size() ? effectifs.get(rang + 1).debut().toLocalDate() : apres;
            long compte = jours(mouvement.debut().toLocalDate(), fin, debut, apres);
            if (mouvement.nature() != NatureMouvement.SORTIE && compte > 0) {
                jours.merge(mouvement.unite(), compte, Long::sum);
            }
        }
        return Map.copyOf(jours);
    }

    private static long jours(LocalDate depart, LocalDate fin, LocalDate debut, LocalDate apres) {
        LocalDate premier = depart.isAfter(debut) ? depart : debut;
        LocalDate dernier = fin.isBefore(apres) ? fin : apres;
        return Math.max(0, ChronoUnit.DAYS.between(premier, dernier));
    }
}
