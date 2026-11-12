package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;

/** Pas de la courbe épidémique : premier jour et cas. */
public record PointCourbeReponse(LocalDate debut, long cas) {
}
