package ca.vinaitsolution.pci.evenement.api.dto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/** Événement : version du formulaire de sa saisie, valeurs, libellés des valeurs de liste, qui l'a saisi et quand. */
public record EvenementReponse(UUID id, FormulaireSaisieReponse formulaire, UUID formulaireId, int version, UUID installationId,
                               LocalDateTime moment, Map<String, String> valeurs, Map<String, OptionReponse> valeursDeListe, String declarePar,
                               Instant declareLe) {
}
