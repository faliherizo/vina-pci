package ca.vinaitsolution.pci.integration.application.mappeur;

import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Reprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.VolumesReprise;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Reprise → rapport présenté (ST-47), depuis l'agrégat ou depuis sa persistance. */
public final class RepriseMappeur {

    private RepriseMappeur() {
    }

    /** Rapport d'une reprise qui vient d'être conclue, avec la portée appliquée. */
    public static RepriseVue vue(Reprise reprise) {
        return vue(new Identite(reprise.id().valeur(), reprise.nature(), reprise.chargement().le()),
                new RepriseVue.Portee(Optional.of(reprise.portee().depuis()), reprise.portee().agentsTries()), reprise.bilan().volumes());
    }

    /** Rapport lu de la persistance. */
    public static RepriseVue vue(Identite identite, RepriseVue.Portee portee, VolumesReprise volumes) {
        return new RepriseVue(identite.id(), identite.nature().name(), identite.chargeLe(), portee, new RepriseVue.Volumes(volumes.lues(),
                volumes.reprises(), volumes.horsProfondeur(), volumes.doublons(), volumes.rejetees()), volumes.tauxRejet());
    }

    /** Identité d'un rapport : identifiant, nature et moment du chargement. */
    public record Identite(UUID id, NatureReprise nature, Instant chargeLe) {
    }
}
