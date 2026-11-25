package ca.vinaitsolution.pci.mortalite.application.vue;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Filtre du registre des décès : période de la date du décès (bornes incluses) et installations visibles (vide : tout le tenant). */
public record PeriodeDecesVue(LocalDate debut, LocalDate fin, Optional<Set<UUID>> installations) {

    public PeriodeDecesVue {
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
        installations = installations.map(Set::copyOf);
    }
}
