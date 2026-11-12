package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Filtre des statistiques de cas (ST-08) : programme, installations visibles (vide : tout le tenant, cas hors séjour compris),
 * période de date de début, bornes incluses.
 */
public record FiltreStatistiquesVue(UUID programme, Optional<Set<UUID>> installations, LocalDate debut, LocalDate fin) {

    public FiltreStatistiquesVue {
        Objects.requireNonNull(programme, "programme");
        Objects.requireNonNull(installations, "installations");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
        installations = installations.map(Set::copyOf);
    }
}
