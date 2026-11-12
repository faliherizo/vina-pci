package ca.vinaitsolution.pci.eclosion.application.vue;

import java.util.Optional;
import java.util.UUID;

/** Cas à rattacher et justification (règle 2). */
public record SaisieRattachementVue(Optional<UUID> cas, Optional<String> justification) {
}
