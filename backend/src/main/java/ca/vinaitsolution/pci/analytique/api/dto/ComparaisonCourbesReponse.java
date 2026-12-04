package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;
import java.util.UUID;

/** Courbes comparées (ST-35) : une série par courbe, toutes de même nombre de points, comparés par rang. */
public record ComparaisonCourbesReponse(UUID programmeId, String mode, String granularite, List<SerieCourbeReponse> series) {
}
