package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.LocalDate;

/** Nombre de cas d'un jour de début (courbe épidémique, ST-08). */
public record CompteJourVue(LocalDate jour, long cas) {
}
