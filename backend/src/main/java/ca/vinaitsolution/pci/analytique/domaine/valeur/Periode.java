package ca.vinaitsolution.pci.analytique.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Période d'analyse, bornes incluses, au plus {@value #JOURS_MAXIMUM} jours (règle 6). */
public record Periode(LocalDate debut, LocalDate fin) {

    public static final int JOURS_MAXIMUM = 366;

    public Periode {
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
        if (!estValide(debut, fin)) {
            throw new IllegalArgumentException("période invalide");
        }
    }

    static final String DEBUT_REQUIS = "analytique.periode.debut-requis";
    static final String FIN_REQUISE = "analytique.periode.fin-requise";
    static final String INVALIDE = "analytique.periode.invalide";

    /** Période saisie : bornes requises (400 par champ), au plus {@value #JOURS_MAXIMUM} jours (400 sur {@code fin}). */
    public static Periode saisie(Optional<LocalDate> debut, Optional<LocalDate> fin) {
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (debut.isEmpty()) {
            erreurs.add(new ErreurChamp("debut", DEBUT_REQUIS));
        }
        if (fin.isEmpty()) {
            erreurs.add(new ErreurChamp("fin", FIN_REQUISE));
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        if (!estValide(debut.get(), fin.get())) {
            throw ValidationEchouee.surLeChamp("fin", INVALIDE);
        }
        return new Periode(debut.get(), fin.get());
    }

    /**
     * Même période un an plus tôt (ST-35, R-1, R-2) : le début recule d'un an (29 février → 28 février) et la période garde son
     * nombre de jours, pour que les deux courbes comptent le même nombre de pas et s'alignent par rang.
     */
    public Periode anneePrecedente() {
        LocalDate debutPrecedent = debut.minusYears(1);
        return new Periode(debutPrecedent, debutPrecedent.plusDays(ChronoUnit.DAYS.between(debut, fin)));
    }

    public static boolean estValide(LocalDate debut, LocalDate fin) {
        return !fin.isBefore(debut) && ChronoUnit.DAYS.between(debut, fin) < JOURS_MAXIMUM;
    }
}
