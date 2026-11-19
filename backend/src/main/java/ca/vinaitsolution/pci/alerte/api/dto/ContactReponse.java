package ca.vinaitsolution.pci.alerte.api.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** Contact d'un patient index (ST-17) : identifiant interne du patient (aucun nom), durée totale, suivi, expositions. */
public record ContactReponse(UUID patientId, long minutes, boolean estSuivi, List<Exposition> expositions) {

    /** Unité partagée et intervalle commun. */
    public record Exposition(UUID installationId, UUID uniteId, LocalDateTime debut, LocalDateTime fin, long minutes) {
    }
}
