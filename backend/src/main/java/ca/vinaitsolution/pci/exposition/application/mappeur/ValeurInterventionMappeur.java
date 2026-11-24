package ca.vinaitsolution.pci.exposition.application.mappeur;

import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.exposition.application.vue.ValeurInterventionVue;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;

import java.util.Optional;

/** Valeur d'un axe d'intervention lue sur les précisions (ST-21) : la clé est le code saisi ; le nom n'existe que pour le chirurgien. */
public final class ValeurInterventionMappeur {

    private ValeurInterventionMappeur() {
    }

    public static Optional<ValeurInterventionVue> valeur(PrecisionsIntervention precisions, AxeInterventionVue axe) {
        if (AxeInterventionVue.CHIRURGIEN.equals(axe)) {
            return precisions.chirurgien().map(chirurgien -> valeur(chirurgien.code(), Optional.of(chirurgien.nom())));
        }
        return precisions.typeChirurgie().map(code -> valeur(code, Optional.empty()));
    }

    public static ValeurInterventionVue valeur(String code, Optional<String> nom) {
        return new ValeurInterventionVue(code, code, nom.filter(texte -> !texte.isBlank()));
    }
}
