package ca.vinaitsolution.pci.analytique.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Courbe épidémique d'un programme et ventilation par installation de la portée (CA-4 ; EF-007, EF-008). */
public record CourbeVue(UUID programmeId, String granularite, List<Point> points, List<Ventilation> ventilation) {

    public CourbeVue {
        points = List.copyOf(points);
        ventilation = List.copyOf(ventilation);
    }

    public record Point(LocalDate debut, long cas) {
    }

    public record Ventilation(UUID installationId, long cas) {
    }
}
