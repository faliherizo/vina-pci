package ca.vinaitsolution.pci.evenement.api.mappeur;

import ca.vinaitsolution.pci.configuration.application.vue.FormulairePublieVue;
import ca.vinaitsolution.pci.evenement.api.dto.ChampSaisieReponse;
import ca.vinaitsolution.pci.evenement.api.dto.EvenementReponse;
import ca.vinaitsolution.pci.evenement.api.dto.FormulaireSaisieReponse;
import ca.vinaitsolution.pci.evenement.api.dto.OptionReponse;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementAfficheVue;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementVue;
import ca.vinaitsolution.pci.evenement.application.vue.OptionVue;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Vues des événements ⇄ DTO de l'API. */
public final class EvenementMappeur {

    private EvenementMappeur() {
    }

    public static OptionReponse option(OptionVue vue) {
        return new OptionReponse(vue.id(), vue.code(), vue.libelles());
    }

    public static FormulaireSaisieReponse formulaire(FormulairePublieVue vue, Map<String, List<OptionVue>> options) {
        return new FormulaireSaisieReponse(vue.id(), vue.code(), vue.libelles(), vue.version(), vue.champs().stream()
                .map(champ -> new ChampSaisieReponse(champ.code(), champ.libelles(), champ.type(), champ.estObligatoire(),
                        champ.longueurMaximale().orElse(null), champ.minimum().orElse(null), champ.maximum().orElse(null),
                        options.getOrDefault(champ.code(), List.of()).stream().map(EvenementMappeur::option).toList())).toList());
    }

    public static EvenementReponse evenement(EvenementAfficheVue vue) {
        EvenementVue evenement = vue.evenement();
        return new EvenementReponse(evenement.id(), vue.formulaire().map(publie -> formulaire(publie, Map.of())).orElse(null),
                evenement.formulaireId(), evenement.version(), evenement.installationId(), evenement.moment(), evenement.valeurs(),
                vue.valeursDeListe().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entree -> option(entree.getValue()))),
                evenement.declaration().par(), evenement.declaration().le());
    }
}
