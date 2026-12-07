package ca.vinaitsolution.pci.parcours.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/** Porteur attendu en clinique (ST-51, UI-92) : ni nom ni identifiant du patient ; {@code clinique} nulle si non transmise. */
public record RendezVousAttenduReponse(UUID id, UUID patientId, UUID installationId, LocalDateTime debut, String clinique) {
}
