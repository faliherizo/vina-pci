package ca.vinaitsolution.pci.patient.api.mappeur;

import ca.vinaitsolution.pci.patient.api.dto.FusionReponse;
import ca.vinaitsolution.pci.patient.application.vue.FusionVue;

/** Vue → réponse : une défusion absente est transmise à {@code null} (contrat d'API). */
public final class FusionMappeur {

    private FusionMappeur() {
    }

    public static FusionReponse reponse(FusionVue vue) {
        return new FusionReponse(vue.id(), vue.survivantId(), vue.absorbeId(), vue.origine(), vue.appliqueeLe(), vue.defusion().isEmpty(),
                vue.defusion().map(defusion -> new FusionReponse.DefusionReponse(defusion.par(), defusion.le(), defusion.motif()))
                        .orElse(null));
    }
}
