package ca.vinaitsolution.pci.surveillance.application.vue;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Critère tel que saisi : nom de type (vérifié contre les types du code), valeurs de catalogue, seuil en heures, délai depuis le
 * retrait (critère d'exposition, ST-03 bis).
 */
public record CritereSaisiVue(String type, List<UUID> valeurs, Optional<Integer> heures, Optional<Integer> heuresRetrait) {

    public CritereSaisiVue {
        Objects.requireNonNull(heures, "heures");
        Objects.requireNonNull(heuresRetrait, "heuresRetrait");
        valeurs = List.copyOf(valeurs);
    }

    /** Critère sans délai depuis le retrait. */
    public CritereSaisiVue(String type, List<UUID> valeurs, Optional<Integer> heures) {
        this(type, valeurs, heures, Optional.empty());
    }
}
