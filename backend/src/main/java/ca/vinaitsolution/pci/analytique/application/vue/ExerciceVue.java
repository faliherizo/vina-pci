package ca.vinaitsolution.pci.analytique.application.vue;

import java.util.List;
import java.util.UUID;

/** Exercice financier du tenant et ses périodes (ST-16 b). */
public record ExerciceVue(UUID id, String nom, List<PeriodeFinanciereVue> periodes) {

    public ExerciceVue {
        periodes = List.copyOf(periodes);
    }
}
