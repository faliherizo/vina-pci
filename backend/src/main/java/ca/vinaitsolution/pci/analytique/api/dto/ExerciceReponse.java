package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;
import java.util.UUID;

/** Exercice financier du tenant (ST-16 b). */
public record ExerciceReponse(UUID id, String nom, List<PeriodeFinanciereReponse> periodes) {
}
