package ca.vinaitsolution.pci.evenement.application.vue;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/** Événement lu : contexte, valeurs par code de champ, qui l'a saisi et quand. */
public record EvenementVue(UUID id, UUID formulaireId, int version, UUID installationId, LocalDateTime moment, Map<String, String> valeurs,
                           Declaration declaration) {

    /** Qui a saisi l'événement, et quand. */
    public record Declaration(String par, Instant le) {
    }

    public EvenementVue {
        valeurs = Map.copyOf(valeurs);
    }
}
