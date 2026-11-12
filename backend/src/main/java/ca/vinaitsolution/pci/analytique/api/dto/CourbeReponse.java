package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;
import java.util.UUID;

/** Courbe épidémique et ventilation par installation (CA-4). */
public record CourbeReponse(UUID programmeId, String granularite, List<PointCourbeReponse> points, List<VentilationReponse> ventilation) {
}
