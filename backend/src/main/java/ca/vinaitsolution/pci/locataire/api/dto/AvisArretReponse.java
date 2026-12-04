package ca.vinaitsolution.pci.locataire.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Avis d'arrêt de la console (ST-41) ; {@code retireLe} vaut {@code null} tant que l'avis n'est pas retiré. */
public record AvisArretReponse(UUID id, Instant debut, Instant fin, String messageFr, String messageEn, boolean tousLesLocataires,
                               List<UUID> locataires, Instant publieLe, Instant retireLe) {
}
