package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;

/** Taux ventilé croisé avec les périodes financières (ST-27) : ventilation sur l'exercice, puis une colonne par période. */
public record VentilationParPeriodeReponse(ResultatVentileReponse exercice, List<Colonne> periodes) {

    /** Une période et la ventilation de l'axe sur ses bornes. */
    public record Colonne(PeriodeFinanciereReponse periode, ResultatVentileReponse ventilation) {
    }
}
