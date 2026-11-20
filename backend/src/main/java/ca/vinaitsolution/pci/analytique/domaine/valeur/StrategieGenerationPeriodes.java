package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Génération d'un calendrier financier proposé (ST-16 b, règle 11, hypothèse H-6) : stratégies fermées du code ; la proposition se
 * corrige avant d'être enregistrée. Un exercice couvre un an à partir de son premier jour.
 */
public enum StrategieGenerationPeriodes {

    /** Douze périodes de 28 jours, la treizième jusqu'à la veille du premier jour de l'exercice suivant (réseau de la santé). */
    TREIZE_PERIODES {
        @Override
        public List<BornesPeriode> generer(LocalDate debut) {
            List<BornesPeriode> periodes = new ArrayList<>(IntStream.range(0, PERIODES_DE_28_JOURS)
                    .mapToObj(rang -> new BornesPeriode(debut.plusDays(28L * rang), debut.plusDays(28L * rang + 27))).toList());
            periodes.add(new BornesPeriode(debut.plusDays(28L * PERIODES_DE_28_JOURS), finExercice(debut)));
            return List.copyOf(periodes);
        }
    },

    /** Douze mois civils glissants à partir du premier jour. */
    MENSUELLE {
        @Override
        public List<BornesPeriode> generer(LocalDate debut) {
            return IntStream.range(0, MOIS).mapToObj(rang -> new BornesPeriode(debut.plusMonths(rang), debut.plusMonths(rang + 1L)
                    .minusDays(1))).toList();
        }
    };

    private static final int PERIODES_DE_28_JOURS = 12;
    private static final int MOIS = 12;

    public abstract List<BornesPeriode> generer(LocalDate debut);

    public static Optional<StrategieGenerationPeriodes> parNom(String nom) {
        return Arrays.stream(values()).filter(strategie -> strategie.name().equals(nom)).findFirst();
    }

    private static LocalDate finExercice(LocalDate debut) {
        return debut.plusYears(1).minusDays(1);
    }
}
