package ca.vinaitsolution.pci.exposition.domaine.valeur;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

/**
 * Période de dénombrement, bornes incluses, au plus {@value #JOURS_MAXIMUM} jours (règle 4). Convention unique : le jour de début
 * d'une présence est compté, son jour de fin ne l'est pas ; une présence en cours compte jusqu'au dernier jour de la période.
 */
public record Periode(LocalDate debut, LocalDate fin) {

    public static final int JOURS_MAXIMUM = 366;

    public Periode {
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
        if (!estValide(debut, fin)) {
            throw new IllegalArgumentException("période invalide");
        }
    }

    public static boolean estValide(LocalDate debut, LocalDate fin) {
        return !fin.isBefore(debut) && ChronoUnit.DAYS.between(debut, fin) < JOURS_MAXIMUM;
    }

    /** Jours de la période couverts par une présence du jour {@code depuis} au jour {@code jusqua} exclu (vide : en cours). */
    public long joursCouverts(LocalDate depuis, Optional<LocalDate> jusqua) {
        LocalDate premier = depuis.isAfter(debut) ? depuis : debut;
        LocalDate apresDernier = jusqua.filter(jour -> jour.isBefore(fin.plusDays(1))).orElse(fin.plusDays(1));
        return Math.max(0, ChronoUnit.DAYS.between(premier, apresDernier));
    }

    public boolean contient(LocalDate jour) {
        return !jour.isBefore(debut) && !jour.isAfter(fin);
    }
}
