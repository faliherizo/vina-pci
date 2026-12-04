package ca.vinaitsolution.pci.organisation.api.mappeur;

import ca.vinaitsolution.pci.organisation.api.dto.ClienteleReponse;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;
import ca.vinaitsolution.pci.organisation.api.dto.InstallationReponse;
import ca.vinaitsolution.pci.organisation.api.dto.UniteReponse;
import ca.vinaitsolution.pci.organisation.api.dto.CatalogueDisponibleReponse;
import ca.vinaitsolution.pci.organisation.api.dto.ParametresOrganisationReponse;
import ca.vinaitsolution.pci.organisation.api.dto.TypeInstallationReponse;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.ParametresOrganisationVue;
import ca.vinaitsolution.pci.organisation.application.vue.TypeInstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;

/** Vues → réponses HTTP. */
public final class OrganisationMappeur {

    private OrganisationMappeur() {
    }

    public static InstallationReponse installation(InstallationVue vue) {
        return new InstallationReponse(vue.id(), vue.code(), vue.nom(), vue.activeDu(), vue.activeAu().orElse(null),
                vue.estActive(), vue.typeId().orElse(null));
    }

    public static TypeInstallationReponse type(TypeInstallationVue vue) {
        return new TypeInstallationReponse(vue.id(), vue.code(), vue.libelles(), vue.estEnVigueur());
    }

    public static ClienteleReponse clientele(ClienteleVue vue) {
        return new ClienteleReponse(vue.id(), vue.code(), vue.libelles(), vue.estEnVigueur());
    }

    public static ParametresOrganisationReponse parametres(ParametresOrganisationVue vue) {
        return new ParametresOrganisationReponse(vue.catalogueTypesInstallationId().orElse(null), vue.catalogueClientelesId().orElse(null),
                vue.catalogues().stream()
                .map(catalogue -> new CatalogueDisponibleReponse(catalogue.id(), catalogue.code(), catalogue.libelles()))
                .toList());
    }

    public static UniteReponse unite(UniteVue vue) {
        return new UniteReponse(vue.id(), vue.installationId(), vue.code(), vue.nom(), vue.clienteleId().orElse(null));
    }
}
