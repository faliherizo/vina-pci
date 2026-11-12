package ca.vinaitsolution.pci.exposition.application.vue;

import java.time.LocalDate;

/** Installation (UUID textuel) et période, bornes incluses, d'un dénominateur demandé par un autre module (ST-08). */
public record PeriodeDenominateurVue(String installationId, LocalDate debut, LocalDate fin) {
}
