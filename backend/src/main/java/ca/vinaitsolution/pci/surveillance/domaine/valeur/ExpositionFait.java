package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/** Exposition du patient soumise au critère d'exposition (ST-03 bis, règle 5) : type, début, retrait éventuel. */
public record ExpositionFait(ValeurRef type, LocalDateTime debut, Optional<LocalDateTime> fin) {

    public ExpositionFait {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
    }
}
