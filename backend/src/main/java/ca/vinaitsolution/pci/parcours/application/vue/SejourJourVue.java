package ca.vinaitsolution.pci.parcours.application.vue;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Un séjour et un jour (ST-36 b) : l'unité occupée ce jour-là est demandée au parcours. */
public record SejourJourVue(UUID sejourId, LocalDate jour) {

    public SejourJourVue {
        Objects.requireNonNull(sejourId, "sejourId");
        Objects.requireNonNull(jour, "jour");
    }
}
