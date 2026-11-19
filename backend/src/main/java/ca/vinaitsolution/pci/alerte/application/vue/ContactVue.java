package ca.vinaitsolution.pci.alerte.application.vue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** Contact d'un patient index (ST-17) : expositions, durée totale en minutes, et s'il est déjà sous suivi actif. */
public record ContactVue(UUID patientId, long minutes, boolean estSuivi, List<ExpositionVue> expositions) {

    public ContactVue {
        expositions = List.copyOf(expositions);
    }

    /** Installation et unité partagées, intervalle commun. */
    public record ExpositionVue(UUID installationId, UUID uniteId, LocalDateTime debut, LocalDateTime fin, long minutes) {
    }
}
