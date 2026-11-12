package ca.vinaitsolution.pci.evenement.application.vue;

import java.util.Map;
import java.util.UUID;

/** Valeur proposée à un champ de type LISTE (ou libellé d'une valeur saisie). */
public record OptionVue(UUID id, String code, Map<String, String> libelles) {

    public OptionVue {
        libelles = Map.copyOf(libelles);
    }
}
