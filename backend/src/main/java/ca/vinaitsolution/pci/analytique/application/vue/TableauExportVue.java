package ca.vinaitsolution.pci.analytique.application.vue;

import java.util.List;
import java.util.Objects;

/**
 * Contenu d'un export (règle 3) : titre et en-têtes en codes de message (traduits par le format, règle 13), lignes de valeurs.
 */
public record TableauExportVue(String titre, List<String> entetes, List<List<String>> lignes) {

    public TableauExportVue {
        Objects.requireNonNull(titre, "titre");
        entetes = List.copyOf(entetes);
        lignes = lignes.stream().map(List::copyOf).toList();
    }
}
