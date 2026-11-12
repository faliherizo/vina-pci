package ca.vinaitsolution.pci.alerte.application.vue;

import java.time.LocalDateTime;
import java.util.UUID;

/** Mouvement reçu de `parcours` (types neutres) : patient, séjour, installation de destination, nature et moment. */
public record MouvementVue(UUID patient, UUID sejour, UUID installation, String nature, LocalDateTime moment) {
}
