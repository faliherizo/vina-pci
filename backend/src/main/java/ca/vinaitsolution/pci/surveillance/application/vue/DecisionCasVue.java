package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Décision de l'historique d'un cas (ST-02, CA-8 ; EF-018). */
public record DecisionCasVue(UUID id, Transition transition, UUID motifId, String auteur, Instant decideLe,
                             Optional<Integer> numeroVersion) {

    public record Transition(UUID departId, UUID arriveeId) {
    }
}
