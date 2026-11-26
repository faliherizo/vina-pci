package ca.vinaitsolution.pci.surveillance.application.vue;

import java.util.Optional;
import java.util.UUID;

/** Cas retenu et résultat de laboratoire qui l'a déclenché (ST-24) ; un cas déclaré n'en a pas. */
public record CasResultatVue(UUID casId, Optional<UUID> resultatId) {
}
