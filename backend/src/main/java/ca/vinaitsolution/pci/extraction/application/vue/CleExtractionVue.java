package ca.vinaitsolution.pci.extraction.application.vue;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Clé telle que la liste la montre à sa propriétaire : jamais le secret ni son empreinte. */
public record CleExtractionVue(UUID id, String libelle, Instant emiseLe, Instant expireLe, Optional<Instant> revoqueeLe,
                               Optional<Instant> derniereUtilisation) {
}
