package ca.vinaitsolution.pci.extraction.api.dto;

import java.time.Instant;
import java.util.UUID;

/** Clé de la liste : état (ACTIVE, EXPIREE, REVOQUEE), jamais le secret. */
public record CleExtractionReponse(UUID id, String libelle, String etat, Instant emiseLe, Instant expireLe, Instant revoqueeLe,
                                   Instant derniereUtilisation) {
}
