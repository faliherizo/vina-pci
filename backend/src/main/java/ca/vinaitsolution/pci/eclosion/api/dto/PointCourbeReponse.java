package ca.vinaitsolution.pci.eclosion.api.dto;

import java.time.LocalDate;

/** Point de la courbe épidémique : cas par date de début. */
public record PointCourbeReponse(LocalDate jour, long nombre) {
}
