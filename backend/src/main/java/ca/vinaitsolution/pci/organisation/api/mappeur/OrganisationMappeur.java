package ca.vinaitsolution.pci.organisation.api.mappeur;

import ca.vinaitsolution.pci.organisation.api.dto.InstallationReponse;
import ca.vinaitsolution.pci.organisation.api.dto.UniteReponse;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;

/** Vues → réponses HTTP. */
public final class OrganisationMappeur {

    private OrganisationMappeur() {
    }

    public static InstallationReponse installation(InstallationVue vue) {
        return new InstallationReponse(vue.id(), vue.code(), vue.nom(), vue.activeDu(), vue.activeAu().orElse(null),
                vue.estActive());
    }

    public static UniteReponse unite(UniteVue vue) {
        return new UniteReponse(vue.id(), vue.installationId(), vue.code(), vue.nom());
    }
}
