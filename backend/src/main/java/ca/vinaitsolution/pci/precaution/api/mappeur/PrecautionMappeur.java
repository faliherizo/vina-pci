package ca.vinaitsolution.pci.precaution.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.precaution.api.dto.CataloguePrecautionReponse;
import ca.vinaitsolution.pci.precaution.api.dto.ParametresPrecautionReponse;
import ca.vinaitsolution.pci.precaution.api.dto.OriginePrecautionReponse;
import ca.vinaitsolution.pci.precaution.api.dto.PrecautionReponse;
import ca.vinaitsolution.pci.precaution.api.dto.ValeurPrecautionReponse;
import ca.vinaitsolution.pci.precaution.application.vue.ParametresPrecautionVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;

public final class PrecautionMappeur {

    private PrecautionMappeur() {
    }

    public static PageReponse<PrecautionReponse> precautions(Page<PrecautionVue> page) {
        return new PageReponse<>(page.elements().stream().map(vue -> new PrecautionReponse(vue.id(), vue.patientId(), vue.installationId(),
                vue.typeId(), vue.motifId(), vue.debut(), vue.levee().map(PrecautionVue.LeveeVue::fin).orElse(null),
                vue.levee().map(PrecautionVue.LeveeVue::motifLeveeId).orElse(null), vue.origine().map(PrecautionMappeur::origine).orElse(null)))
                .toList(), page.page(), page.taille(), page.total(), page.totalPages());
    }

    private static OriginePrecautionReponse origine(PrecautionVue.Origine origine) {
        return new OriginePrecautionReponse(origine.notes().orElse(null), origine.prelevementLe().orElse(null),
                origine.resultat().orElse(null));
    }

    public static ParametresPrecautionReponse parametres(ParametresPrecautionVue vue) {
        ParametresPrecautionVue.Designations designations = vue.designations();
        return new ParametresPrecautionReponse(designations.types().orElse(null), designations.motifs().orElse(null),
                designations.motifsLevee().orElse(null), vue.catalogues().stream()
                .map(catalogue -> new CataloguePrecautionReponse(catalogue.id(), catalogue.code(), catalogue.libelles())).toList(),
                valeurs(vue.valeurs().types()), valeurs(vue.valeurs().motifs()), valeurs(vue.valeurs().motifsLevee()));
    }

    private static List<ValeurPrecautionReponse> valeurs(List<ValeurCatalogueVue> valeurs) {
        return valeurs.stream().map(valeur -> new ValeurPrecautionReponse(valeur.id(), valeur.code(), valeur.libelles(),
                valeur.estEnVigueur())).toList();
    }
}
