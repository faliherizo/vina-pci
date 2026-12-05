package ca.vinaitsolution.pci.extraction.domaine.valeur;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** Ce qui change au cours de la vie d'une clé : révocation et dernière utilisation. */
public record Usage(Optional<Instant> revoqueeLe, Optional<Instant> derniereUtilisation) {

    public Usage {
        Objects.requireNonNull(revoqueeLe, "revoqueeLe");
        Objects.requireNonNull(derniereUtilisation, "derniereUtilisation");
    }

    public static Usage neuf() {
        return new Usage(Optional.empty(), Optional.empty());
    }

    public Usage revoque(Instant instant) {
        return new Usage(Optional.of(instant), derniereUtilisation);
    }

    public Usage utilise(Instant instant) {
        return new Usage(revoqueeLe, Optional.of(instant));
    }
}
