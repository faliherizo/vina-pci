package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;

/** Période numérotée d'un exercice financier, bornes incluses (ST-16 b). */
public record PeriodeFinanciereReponse(int numero, LocalDate debut, LocalDate fin) {
}
