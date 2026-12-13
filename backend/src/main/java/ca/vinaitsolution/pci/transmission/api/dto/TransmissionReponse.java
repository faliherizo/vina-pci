package ca.vinaitsolution.pci.transmission.api.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Transmission de la file : destination, nature (CAS ou PORTAGE, ST-28) et identifiant de l'élément visé, identifiant interne du
 * patient (ou null, ST-76), statut, tentatives, prochain essai, motif du dernier écart (ou null).
 */
public record TransmissionReponse(UUID id, String destination, String nature, UUID objet, UUID patient, String statut, int tentatives,
                                  Instant prochainEssai, String motif, Instant prepareeLe) {
}
