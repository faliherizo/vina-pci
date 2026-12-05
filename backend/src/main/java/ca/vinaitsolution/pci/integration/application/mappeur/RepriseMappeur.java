package ca.vinaitsolution.pci.integration.application.mappeur;

import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.VolumesReprise;

import java.time.Instant;
import java.util.UUID;

/** Reprise → rapport présenté (ST-47), depuis l'agrégat ou depuis sa persistance. */
public final class RepriseMappeur {

    private RepriseMappeur() {
    }

    public static RepriseVue vue(UUID id, NatureReprise nature, Instant chargeLe, VolumesReprise volumes) {
        return new RepriseVue(id, nature.name(), chargeLe, new RepriseVue.Volumes(volumes.lues(), volumes.reprises(), volumes.horsProfondeur(),
                volumes.doublons(), volumes.rejetees()), volumes.tauxRejet());
    }
}
