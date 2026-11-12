package ca.vinaitsolution.pci.evenement.application.vue;

import ca.vinaitsolution.pci.configuration.application.vue.FormulairePublieVue;

import java.util.List;
import java.util.Map;

/** Formulaire publié proposé à la saisie, avec les valeurs en vigueur de chaque champ de type LISTE (par code de champ). */
public record FormulaireSaisieVue(FormulairePublieVue formulaire, Map<String, List<OptionVue>> options) {

    public FormulaireSaisieVue {
        options = Map.copyOf(options);
    }
}
