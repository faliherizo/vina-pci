package ca.vinaitsolution.pci.transmission.application.vue;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Transmission telle que lue : destination, cas visé, statut, tentatives, prochain essai, motif du dernier écart. */
public record TransmissionVue(UUID id, String destination, UUID cas, String statut, int tentatives, Instant prochainEssai, Optional<String> motif,
                              Instant prepareeLe) {
}
