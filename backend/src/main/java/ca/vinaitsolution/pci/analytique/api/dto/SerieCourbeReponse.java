package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Une courbe comparée (ST-35) ; {@code installationId} nul : toute la portée. */
public record SerieCourbeReponse(UUID installationId, LocalDate debut, LocalDate fin, List<PointCourbeReponse> points) {
}
