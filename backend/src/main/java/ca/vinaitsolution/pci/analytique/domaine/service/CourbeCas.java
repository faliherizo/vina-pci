package ca.vinaitsolution.pci.analytique.domaine.service;

import ca.vinaitsolution.pci.analytique.domaine.valeur.Granularite;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Periode;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Courbe épidémique d'un programme (EF-008, CA-4) : cas par jour ou par semaine de début, de tout le premier au dernier pas de la
 * période, pas sans cas compris. La semaine k regroupe les jours [début + 7k, début + 7k + 6].
 */
public final class CourbeCas {

    /** Pas de la courbe : premier jour et nombre de cas. */
    public record Point(LocalDate debut, long cas) {
    }

    private CourbeCas() {
    }

    public static List<Point> construire(Map<LocalDate, Long> casParJour, Periode periode, Granularite granularite) {
        int pas = granularite.jours();
        long jours = ChronoUnit.DAYS.between(periode.debut(), periode.fin()) + 1;
        int nombre = (int) ((jours + pas - 1) / pas);
        return IntStream.range(0, nombre).mapToObj(rang -> {
            LocalDate premier = periode.debut().plusDays((long) rang * pas);
            long cas = IntStream.range(0, pas).mapToObj(premier::plusDays).filter(jour -> !jour.isAfter(periode.fin()))
                    .mapToLong(jour -> casParJour.getOrDefault(jour, 0L)).sum();
            return new Point(premier, cas);
        }).toList();
    }
}
