package ca.vinaitsolution.pci.eclosion.application.vue;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Lieux (installations) et mesures (valeurs du catalogue désigné) d'une éclosion (règle 5). */
public record SaisiePerimetreVue(Set<UUID> lieux, Set<UUID> mesures) {

    public SaisiePerimetreVue {
        lieux = Set.copyOf(Objects.requireNonNull(lieux, "lieux"));
        mesures = Set.copyOf(Objects.requireNonNull(mesures, "mesures"));
    }
}
