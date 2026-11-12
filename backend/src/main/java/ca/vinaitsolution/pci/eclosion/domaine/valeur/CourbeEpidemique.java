package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Courbe épidémique d'une éclosion (EF-008, CA-4) : nombre de cas par date de début, jours sans cas compris. */
public record CourbeEpidemique(List<Point> points) {

    public record Point(LocalDate jour, long nombre) {

        public Point {
            Objects.requireNonNull(jour, "jour");
        }
    }

    public CourbeEpidemique {
        points = List.copyOf(Objects.requireNonNull(points, "points"));
    }

    public static CourbeEpidemique de(Collection<LocalDate> debuts) {
        if (debuts.isEmpty()) {
            return new CourbeEpidemique(List.of());
        }
        Map<LocalDate, Long> parJour = debuts.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        LocalDate premier = debuts.stream().min(LocalDate::compareTo).orElseThrow();
        LocalDate dernier = debuts.stream().max(LocalDate::compareTo).orElseThrow();
        return new CourbeEpidemique(premier.datesUntil(dernier.plusDays(1))
                .map(jour -> new Point(jour, parJour.getOrDefault(jour, 0L))).toList());
    }
}
