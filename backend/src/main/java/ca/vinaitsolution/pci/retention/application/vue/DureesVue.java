package ca.vinaitsolution.pci.retention.application.vue;

import java.util.List;
import java.util.Map;

/** Durées fixées par catégorie et catégories proposées, avec leurs bornes. */
public record DureesVue(Map<String, Integer> durees, List<CategorieVue> categories) {

    public DureesVue {
        durees = Map.copyOf(durees);
        categories = List.copyOf(categories);
    }
}
