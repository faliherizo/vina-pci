package ca.vinaitsolution.pci.laboratoire.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.laboratoire.api.dto.CatalogueLaboratoireReponse;
import ca.vinaitsolution.pci.laboratoire.api.dto.ParametresLaboratoireReponse;
import ca.vinaitsolution.pci.laboratoire.api.dto.ResultatReponse;
import ca.vinaitsolution.pci.laboratoire.api.dto.VersionResultatReponse;
import ca.vinaitsolution.pci.laboratoire.application.vue.ParametresLaboratoireVue;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatVue;

public final class LaboratoireMappeur {

    private LaboratoireMappeur() {
    }

    public static ParametresLaboratoireReponse parametres(ParametresLaboratoireVue vue) {
        return new ParametresLaboratoireReponse(vue.catalogueSpecimensId().orElse(null),
                vue.catalogueOrganismesId().orElse(null), vue.codesObservationOrganisme(), vue.catalogues().stream()
                .map(catalogue -> new CatalogueLaboratoireReponse(catalogue.id(), catalogue.code(), catalogue.libelles()))
                .toList());
    }

    public static PageReponse<ResultatReponse> resultats(Page<ResultatVue> page) {
        return new PageReponse<>(page.elements().stream().map(LaboratoireMappeur::resultat).toList(), page.page(),
                page.taille(), page.total(), page.totalPages());
    }

    private static ResultatReponse resultat(ResultatVue vue) {
        return new ResultatReponse(vue.id(), vue.patientId(), vue.systemeSource(), vue.identifiantSource(), vue.versions().stream()
                .map(version -> new VersionResultatReponse(version.numero(), version.statut(),
                        version.sejourId().orElse(null), version.typeSpecimenId(), version.organismeIds(),
                        version.preleveLe(), version.recuLe())).toList());
    }
}
