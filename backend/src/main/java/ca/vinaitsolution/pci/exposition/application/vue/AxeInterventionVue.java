package ca.vinaitsolution.pci.exposition.application.vue;

import java.util.Objects;
import java.util.Set;

/** Axe de ventilation d'une intervention (ST-21) : stratégies fermées du code. Record à valeurs connues, publiable entre modules. */
public record AxeInterventionVue(String code) {

    private static final Set<String> CONNUS = Set.of("CHIRURGIEN", "TYPE_CHIRURGIE");
    public static final AxeInterventionVue CHIRURGIEN = new AxeInterventionVue("CHIRURGIEN");
    public static final AxeInterventionVue TYPE_CHIRURGIE = new AxeInterventionVue("TYPE_CHIRURGIE");

    public AxeInterventionVue {
        Objects.requireNonNull(code, "code");
        if (!CONNUS.contains(code)) {
            throw new IllegalArgumentException("axe d'intervention inconnu");
        }
    }
}
