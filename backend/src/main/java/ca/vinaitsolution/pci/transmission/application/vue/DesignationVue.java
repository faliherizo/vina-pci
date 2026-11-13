package ca.vinaitsolution.pci.transmission.application.vue;

import java.util.List;
import java.util.Optional;

/** État déclencheur et programmes déclarables (identifiants de valeurs de catalogue du tenant). */
public record DesignationVue(Optional<String> etatDeclencheur, List<String> programmes) {

    public DesignationVue {
        programmes = List.copyOf(programmes);
    }
}
