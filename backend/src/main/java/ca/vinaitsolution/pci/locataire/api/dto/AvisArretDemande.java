package ca.vinaitsolution.pci.locataire.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Avis d'arrêt saisi dans la console (ST-41) : dates ISO 8601 avec fuseau ; {@code locataires} ignoré si tous sont visés. */
public record AvisArretDemande(Instant debut, Instant fin, String messageFr, String messageEn, Boolean tousLesLocataires,
                               List<UUID> locataires) {
}
