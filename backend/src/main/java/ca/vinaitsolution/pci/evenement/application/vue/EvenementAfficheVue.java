package ca.vinaitsolution.pci.evenement.application.vue;

import ca.vinaitsolution.pci.configuration.application.vue.FormulairePublieVue;

import java.util.Map;
import java.util.Optional;

/**
 * Événement prêt à afficher (MT-06 b, règle 5, CA-4) : avec la version du formulaire **de sa saisie** et le libellé des valeurs de
 * liste (en vigueur ou non).
 */
public record EvenementAfficheVue(EvenementVue evenement, Optional<FormulairePublieVue> formulaire, Map<String, OptionVue> valeursDeListe) {

    public EvenementAfficheVue {
        valeursDeListe = Map.copyOf(valeursDeListe);
    }
}
