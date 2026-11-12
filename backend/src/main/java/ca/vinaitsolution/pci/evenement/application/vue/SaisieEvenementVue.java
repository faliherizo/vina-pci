package ca.vinaitsolution.pci.evenement.application.vue;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Événement saisi : formulaire, installation, moment et valeurs brutes par code de champ (contrôlées côté serveur). */
public record SaisieEvenementVue(Optional<UUID> formulaire, Optional<UUID> installation, Optional<LocalDateTime> moment,
                                 Map<String, String> valeurs) {

    public SaisieEvenementVue {
        valeurs = Map.copyOf(valeurs);
    }
}
