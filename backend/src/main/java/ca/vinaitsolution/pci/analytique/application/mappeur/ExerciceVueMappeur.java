package ca.vinaitsolution.pci.analytique.application.mappeur;

import ca.vinaitsolution.pci.analytique.application.vue.ExerciceVue;
import ca.vinaitsolution.pci.analytique.application.vue.PeriodeFinanciereVue;
import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.valeur.BornesPeriode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PeriodeFinanciere;

import java.util.List;
import java.util.stream.IntStream;

/** Exercice financier ⇄ vues (ST-16 b). */
public final class ExerciceVueMappeur {

    private ExerciceVueMappeur() {
    }

    public static ExerciceVue vue(ExerciceFinancier exercice) {
        return new ExerciceVue(exercice.id().valeur(), exercice.nom().valeur(), exercice.periodes().stream()
                .map(ExerciceVueMappeur::periode).toList());
    }

    public static PeriodeFinanciereVue periode(PeriodeFinanciere periode) {
        return new PeriodeFinanciereVue(periode.numero(), periode.bornes().debut(), periode.bornes().fin());
    }

    /** Périodes proposées par une stratégie, numérotées dans l'ordre. */
    public static List<PeriodeFinanciereVue> periodes(List<BornesPeriode> bornes) {
        return IntStream.range(0, bornes.size()).mapToObj(rang -> periode(new PeriodeFinanciere(rang + 1, bornes.get(rang)))).toList();
    }
}
