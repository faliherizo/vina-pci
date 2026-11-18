package ca.vinaitsolution.pci.transmission.api.dto;

import java.time.Instant;
import java.util.UUID;

/** Transmission de la file : destination, cas visé, statut, tentatives, prochain essai, motif du dernier écart (ou null). */
public record TransmissionReponse(UUID id, String destination, UUID cas, String statut, int tentatives, Instant prochainEssai, String motif,
                                  Instant prepareeLe) {
}
