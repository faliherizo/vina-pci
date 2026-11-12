package ca.vinaitsolution.pci.alerte.application.vue;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/** Alerte porteur : aucune donnée nominative, seulement des identifiants internes et des valeurs de catalogue (règle 3). */
public record AlerteVue(UUID id, Origine origine, Mouvement mouvement, Instant emiseLe, Optional<Accuse> accuse) {

    public record Origine(UUID portageId, UUID patientId, UUID agentId) {
    }

    public record Mouvement(UUID installationId, String nature, LocalDateTime moment) {
    }

    public record Accuse(String auteur, Instant le) {
    }
}
