package ca.vinaitsolution.pci.retention.application.vue;

import java.time.Instant;
import java.util.UUID;

/** Purge consignée telle que lue. */
public record PurgeVue(UUID id, String categorie, Instant avant, int detruites, Instant executeeLe) {
}
