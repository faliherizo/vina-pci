package ca.vinaitsolution.pci.evenement.api.dto;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/** Événement saisi : formulaire, installation, moment, valeurs par code de champ. */
public record EvenementDemande(UUID formulaireId, UUID installationId, LocalDateTime moment, Map<String, String> valeurs) {
}
