package ca.vinaitsolution.pci.analytique.application.vue;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Saisie d'un indicateur (règle 5) : code, libellés par langue (français requis), formule. */
public record SaisieIndicateurVue(Optional<String> code, Map<String, String> libelles, SaisieFormuleVue formule) {

    public SaisieIndicateurVue {
        libelles = Map.copyOf(Objects.requireNonNull(libelles, "libelles"));
        Objects.requireNonNull(formule, "formule");
    }
}
