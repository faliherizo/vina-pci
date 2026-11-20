package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Bornes incluses d'une période financière (ST-16 b). */
public record BornesPeriode(LocalDate debut, LocalDate fin) {

    public BornesPeriode {
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
    }

    public boolean estInversee() {
        return fin.isBefore(debut);
    }

    /** Vrai si cette période commence le lendemain de la précédente : ni trou ni chevauchement. */
    public boolean suit(BornesPeriode precedente) {
        return debut.equals(precedente.fin().plusDays(1));
    }

    public long jours() {
        return ChronoUnit.DAYS.between(debut, fin) + 1;
    }
}
