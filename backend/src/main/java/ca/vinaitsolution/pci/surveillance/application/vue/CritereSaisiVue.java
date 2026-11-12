package ca.vinaitsolution.pci.surveillance.application.vue;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Critère tel que saisi : nom de type (vérifié contre les types du code), valeurs de catalogue, seuil en heures. */
public record CritereSaisiVue(String type, List<UUID> valeurs, Optional<Integer> heures) {

    public CritereSaisiVue {
        Objects.requireNonNull(heures, "heures");
        valeurs = List.copyOf(valeurs);
    }
}
