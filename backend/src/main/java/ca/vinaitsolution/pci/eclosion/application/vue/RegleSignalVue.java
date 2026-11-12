package ca.vinaitsolution.pci.eclosion.application.vue;

import java.util.Optional;
import java.util.UUID;

/** Règle de signal saisie (règle 6). */
public record RegleSignalVue(Optional<UUID> programme, Optional<Integer> seuil, Optional<Integer> fenetreJours) {
}
