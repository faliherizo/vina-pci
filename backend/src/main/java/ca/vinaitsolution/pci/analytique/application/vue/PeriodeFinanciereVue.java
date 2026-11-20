package ca.vinaitsolution.pci.analytique.application.vue;

import java.time.LocalDate;

/** Période d'un exercice financier : numéro et bornes incluses (ST-16 b). */
public record PeriodeFinanciereVue(int numero, LocalDate debut, LocalDate fin) {
}
