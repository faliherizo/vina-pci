package ca.vinaitsolution.pci.notification.api.dto;

import java.time.Instant;
import java.util.UUID;

/** Avis dans l'application (ST-32) : type, vue vers laquelle il mène, moment, état « lu » du lecteur. */
public record AvisReponse(UUID id, String type, String chemin, Instant emisLe, boolean lu) {
}
