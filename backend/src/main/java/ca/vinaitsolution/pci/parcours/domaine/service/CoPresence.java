package ca.vinaitsolution.pci.parcours.domaine.service;

import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Co-présence dans une unité (ST-17) : intervalles de présence reconstitués des mouvements effectifs d'un séjour, dans l'ordre de
 * l'historique (chaque admission ou transfert court jusqu'au mouvement effectif suivant ; la sortie clôt le séjour ; sans suivant,
 * présence en cours), bornés à une période ; puis intervalles communs à deux séjours dans une même unité.
 */
public final class CoPresence {

    private CoPresence() {
    }

    /** Présence dans une unité, du début inclus à la fin exclue. */
    public record Intervalle(UniteRef unite, LocalDateTime debut, LocalDateTime fin) {
    }

    /** Intervalles de présence du séjour qui recoupent la période [{@code debut}, {@code fin}[, bornés à celle-ci. */
    public static List<Intervalle> intervalles(List<Mouvement> mouvements, LocalDateTime debut, LocalDateTime fin) {
        List<Mouvement> effectifs = mouvements.stream().filter(Mouvement::estEffectif).toList();
        List<Intervalle> intervalles = new ArrayList<>();
        for (int rang = 0; rang < effectifs.size(); rang++) {
            Mouvement mouvement = effectifs.get(rang);
            LocalDateTime suivant = rang + 1 < effectifs.size() ? effectifs.get(rang + 1).debut() : fin;
            LocalDateTime premier = plusTard(mouvement.debut(), debut);
            LocalDateTime dernier = plusTot(suivant, fin);
            if (mouvement.nature() != NatureMouvement.SORTIE && premier.isBefore(dernier)) {
                intervalles.add(new Intervalle(mouvement.unite(), premier, dernier));
            }
        }
        return List.copyOf(intervalles);
    }

    /** Intervalles communs, dans une même unité, entre ceux du patient index et ceux d'un autre séjour. */
    public static List<Intervalle> communs(List<Intervalle> index, List<Intervalle> autres) {
        return autres.stream().flatMap(autre -> index.stream().filter(present -> present.unite().equals(autre.unite()))
                        .map(present -> new Intervalle(autre.unite(), plusTard(autre.debut(), present.debut()),
                                plusTot(autre.fin(), present.fin()))))
                .filter(commun -> commun.debut().isBefore(commun.fin())).toList();
    }

    private static LocalDateTime plusTard(LocalDateTime premier, LocalDateTime second) {
        return premier.isAfter(second) ? premier : second;
    }

    private static LocalDateTime plusTot(LocalDateTime premier, LocalDateTime second) {
        return premier.isBefore(second) ? premier : second;
    }
}
