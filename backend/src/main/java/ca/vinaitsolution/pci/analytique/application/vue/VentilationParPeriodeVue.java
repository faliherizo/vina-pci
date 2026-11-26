package ca.vinaitsolution.pci.analytique.application.vue;

import java.util.List;

/**
 * Taux ventilé croisé avec les périodes financières (ST-27) : ventilation de l'axe sur l'exercice entier, puis une colonne par période
 * de l'exercice, dans leur ordre, portant la ventilation de l'axe recalculée sur les bornes de la période.
 */
public record VentilationParPeriodeVue(ResultatVentileVue exercice, List<Colonne> periodes) {

    public VentilationParPeriodeVue {
        periodes = List.copyOf(periodes);
    }

    /** Une période de l'exercice et la ventilation de l'axe sur ses bornes. */
    public record Colonne(PeriodeFinanciereVue periode, ResultatVentileVue ventilation) {
    }
}
