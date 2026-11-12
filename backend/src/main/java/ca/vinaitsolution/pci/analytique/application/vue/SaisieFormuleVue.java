package ca.vinaitsolution.pci.analytique.application.vue;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Formule saisie (règle 5) : programme, états retenus, dénominateur (PATIENTS_JOURS ou EXPOSITION), type, multiplicateur. */
public record SaisieFormuleVue(Optional<UUID> programme, Set<UUID> etats, Optional<String> denominateur, Optional<UUID> typeExposition,
                               Optional<Integer> multiplicateur) {

    public SaisieFormuleVue {
        etats = Set.copyOf(Objects.requireNonNull(etats, "etats"));
    }
}
