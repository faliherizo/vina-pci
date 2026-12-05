package ca.vinaitsolution.pci.exposition.application.mappeur;

import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.exposition.application.vue.ValeurInterventionVue;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;

import java.util.Optional;

/**
 * Valeur d'un axe d'intervention lue sur les précisions (ST-21) : la clé est le code. L'exposition ne porte aucun nom ; celui d'un
 * chirurgien est ajouté depuis le catalogue du tenant (ST-37).
 */
public final class ValeurInterventionMappeur {

    private ValeurInterventionMappeur() {
    }

    public static Optional<ValeurInterventionVue> valeur(PrecisionsIntervention precisions, AxeInterventionVue axe) {
        if (AxeInterventionVue.CHIRURGIEN.equals(axe)) {
            return precisions.chirurgien().map(chirurgien -> valeur(chirurgien.code(), Optional.empty()));
        }
        return precisions.typeChirurgie().map(code -> valeur(code, Optional.empty()));
    }

    /** Le nom, s'il existe, est le libellé d'une valeur du référentiel : jamais vide (ST-37). */
    public static ValeurInterventionVue valeur(String code, Optional<String> nom) {
        return new ValeurInterventionVue(code, code, nom);
    }
}
