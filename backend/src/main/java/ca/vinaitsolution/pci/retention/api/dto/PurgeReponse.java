package ca.vinaitsolution.pci.retention.api.dto;

import java.time.Instant;
import java.util.UUID;

/** Purge consignée : catégorie, date limite appliquée, nombre détruit, moment. */
public record PurgeReponse(UUID id, String categorie, Instant avant, int detruites, Instant executeeLe) {
}
